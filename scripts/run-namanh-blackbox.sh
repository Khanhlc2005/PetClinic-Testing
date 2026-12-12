#!/usr/bin/env bash
# Chạy từng ca BB trên MySQL mẫu sạch, lưu log và tiếp tục khi phát hiện lỗi ứng dụng.
set -u

project_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$project_dir" || exit 2

db_port="${PETCLINIC_MYSQL_PORT:-3307}"
web_port="${PETCLINIC_WEB_PORT:-8081}"
headless="${HEADLESS:-true}"
result_dir="$project_dir/docs/namanh/blackbox-runs"
archive="$result_dir/nhat-ky-27-ca.tar.gz"
app_jar="$project_dir/target/spring-petclinic-4.0.0-SNAPSHOT.jar"
mkdir -p "$result_dir"

# Lấy lại nhật ký cũ để cập nhật khi chỉ chạy lại một ca.
if [ -f "$archive" ] && [ ! -d "$result_dir/BB_05_01" ]; then
  tar -xzf "$archive" -C "$result_dir" || exit 2
fi

if [ "$#" -eq 0 ]; then
  cases=()
  for number in $(seq -w 1 17); do cases+=("BB_05_$number"); done
  for number in $(seq -w 1 10); do cases+=("BB_06_$number"); done
else
  cases=("$@")
fi

for case_id in "${cases[@]}"; do
  if [[ ! "$case_id" =~ ^BB_(05|06)_(0[1-9]|1[0-7])$ ]]; then
    echo "Mã ca không hợp lệ: $case_id" >&2
    exit 2
  fi
  if [[ "$case_id" == BB_06_* && ! "$case_id" =~ ^BB_06_(0[1-9]|10)$ ]]; then
    echo "UC06 chỉ có 10 ca: $case_id" >&2
    exit 2
  fi
done

if curl --silent --max-time 2 "http://localhost:$web_port/" >/dev/null; then
  echo "Cổng $web_port đang có web chạy. Hãy dừng web trước khi chạy bộ cô lập." >&2
  exit 2
fi

if [ "${SKIP_BUILD:-false}" != "true" ]; then
  echo "Đóng gói PetClinic để khởi động lại nhanh cho từng ca..."
  ./mvnw package -DskipTests -q || exit 2
fi
if [ ! -f "$app_jar" ]; then
  echo "Không tìm thấy tệp ứng dụng: $app_jar" >&2
  exit 2
fi

app_pid=""
stop_app() {
  if [ -n "$app_pid" ] && kill -0 "$app_pid" 2>/dev/null; then
    kill "$app_pid" 2>/dev/null || true
    wait "$app_pid" 2>/dev/null || true
  fi
  app_pid=""
}
trap stop_app EXIT INT TERM

summary="$result_dir/tong-hop.tsv"
printf 'Ma_ca\tKet_qua\tBao_cao_trong_archive\n' > "$summary"
passed=0
failed=0

for case_id in "${cases[@]}"; do
  echo "Đang chạy $case_id trên dữ liệu mẫu sạch..."
  case_dir="$result_dir/$case_id"
  mkdir -p "$case_dir"
  if ! timeout 120 env PETCLINIC_MYSQL_PORT="$db_port" ./scripts/reset-db.sh > "$case_dir/reset.log" 2>&1; then
    echo "Không đặt lại được MySQL cho $case_id" >&2
    printf '%s\tLOI_MOI_TRUONG\t%s\n' "$case_id" "$case_id/ket-qua.txt" >> "$summary"
    failed=$((failed + 1))
    continue
  fi

  MYSQL_URL="jdbc:mysql://localhost:$db_port/petclinic" java -jar "$app_jar" \
    --spring.profiles.active=mysql --server.port="$web_port" > "$case_dir/app.log" 2>&1 &
  app_pid=$!

  ready=false
  for attempt in $(seq 1 60); do
    if [ "$(curl --silent --max-time 2 --output /dev/null --write-out '%{http_code}' \
      "http://localhost:$web_port/owners/1" || true)" = "200" ]; then
      ready=true
      break
    fi
    if ! kill -0 "$app_pid" 2>/dev/null; then break; fi
    sleep 1
  done
  if [ "$ready" != true ]; then
    echo "Web chưa sẵn sàng cho $case_id; xem $case_dir/app.log" >&2
    printf '%s\tLOI_MOI_TRUONG\t%s\n' "$case_id" "$case_id/ket-qua.txt" >> "$summary"
    failed=$((failed + 1))
    stop_app
    continue
  fi

  if [[ "$case_id" == BB_05_* ]]; then
    class_name="Uc05PetBlackBoxTests"
  else
    class_name="Uc06PetBlackBoxTests"
  fi

  if (cd selenium-tests && ../mvnw -f pom.xml test \
    "-Dtest=$class_name#$case_id" \
    "-Dheadless=$headless" \
    "-DbaseUrl=http://localhost:$web_port" \
    "-DdbUrl=jdbc:mysql://localhost:$db_port/petclinic") > "$case_dir/test.log" 2>&1; then
    result="DAT"
    passed=$((passed + 1))
  else
    result="KHONG_DAT"
    failed=$((failed + 1))
  fi

  cp "selenium-tests/target/surefire-reports/TEST-org.springframework.samples.petclinic.selenium.namanh.$class_name.xml" \
    "$case_dir/ket-qua.xml" 2>/dev/null || true
  cp "selenium-tests/target/surefire-reports/org.springframework.samples.petclinic.selenium.namanh.$class_name.txt" \
    "$case_dir/ket-qua.txt" 2>/dev/null || true
  printf '%s\t%s\t%s\n' "$case_id" "$result" "$case_id/ket-qua.txt" >> "$summary"
  echo "$case_id: $result"
  stop_app
done

echo "Hoàn tất: $passed đạt, $failed không đạt hoặc lỗi môi trường. Tổng hợp: $summary"
all_summary="$result_dir/tong-hop-27-ca.tsv"
printf 'Ma_ca\tKet_qua\tBao_cao_trong_archive\n' > "$all_summary"
for uc in 05 06; do
  if [ "$uc" = 05 ]; then maximum=17; else maximum=10; fi
  for number in $(seq -w 1 "$maximum"); do
    case_id="BB_${uc}_${number}"
    case_dir="$result_dir/$case_id"
    report="$case_dir/ket-qua.txt"
    if [ ! -f "$report" ]; then
      result="CHUA_CHAY"
    elif rg -q 'Tests run: 1, Failures: 0, Errors: 0, Skipped: 0' "$report"; then
      result="DAT"
    else
      result="KHONG_DAT"
    fi
    printf '%s\t%s\t%s\n' "$case_id" "$result" "$case_id/ket-qua.txt" >> "$all_summary"
  done
done
echo "Tổng hợp 27 ca mới nhất: $all_summary"

# Gói nhật ký chi tiết thành một tệp; giữ bảng tổng hợp ở ngoài để đọc nhanh.
case_dirs=()
for dir in "$result_dir"/BB_05_* "$result_dir"/BB_06_*; do
  [ -d "$dir" ] && case_dirs+=("${dir##*/}")
done
if [ "${#case_dirs[@]}" -gt 0 ]; then
  archived_items=("${case_dirs[@]}")
  if [ -f "$result_dir/tong-hop-luot-dau.tsv" ]; then
    archived_items+=("tong-hop-luot-dau.tsv")
  fi
  if tar -czf "$archive.tmp" -C "$result_dir" "${archived_items[@]}" \
    && tar -tzf "$archive.tmp" >/dev/null; then
    mv "$archive.tmp" "$archive"
    for dir in "${case_dirs[@]}"; do rm -r -- "$result_dir/$dir"; done
    rm -f -- "$result_dir/tong-hop-luot-dau.tsv"
  else
    rm -f -- "$archive.tmp"
    echo "Không gói được nhật ký; giữ nguyên các thư mục ca kiểm thử." >&2
    exit 2
  fi
fi

# Ảnh hộp đen khác chỉ là ảnh chẩn đoán tự sinh, có thể tạo lại khi chạy test.
find "$project_dir/docs/namanh/screenshots" -maxdepth 1 -type f -name 'BB_*.png' \
  ! -name 'BB_05_07.png' ! -name 'BB_05_08.png' -delete
if [ "$failed" -gt 0 ]; then exit 1; fi
