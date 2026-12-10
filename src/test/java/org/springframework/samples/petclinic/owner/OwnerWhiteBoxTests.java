package org.springframework.samples.petclinic.owner;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * White-box (Basis Path) unit tests for {@link Owner#addPet(Pet)} (V(G) = 5).
 *
 * @author Khanh Vu
 */
class OwnerWhiteBoxTests {

	private Pet createPet(Integer id, String name) {
		Pet pet = new Pet();
		pet.setId(id);
		pet.setName(name);
		return pet;
	}

	@Test
	@DisplayName("WB-addPet-P1: Path 1 -> 2 -> 9 (pet is null -> returns early)")
	void testAddPet_NullPet_P1() {
		Owner owner = new Owner();

		owner.addPet(null);

		assertThat(owner.getPets()).isEmpty();
	}

	@Test
	@DisplayName("WB-addPet-P2: Path 1 -> 3 -> 4 -> 9 (same Pet reference already in list)")
	void testAddPet_SameInstanceAlreadyPresent_P2() {
		Owner owner = new Owner();
		Pet pet = createPet(1, "Leo");
		owner.addPet(pet);

		owner.addPet(pet);

		assertThat(owner.getPets()).hasSize(1).containsExactly(pet);
	}

	@Test
	@DisplayName("WB-addPet-P3: Path 1 -> 3 -> 5 -> 8 -> 9 (empty pets list -> 0 loop iterations)")
	void testAddPet_EmptyListAddsPet_P3() {
		Owner owner = new Owner();
		Pet pet = createPet(null, "Max");

		owner.addPet(pet);

		assertThat(owner.getPets()).hasSize(1).containsExactly(pet);
	}

	@Test
	@DisplayName("WB-addPet-P4: Path 1 -> 3 -> 5 -> 6 -> 7 -> 9 (distinct Pet instance with duplicate persisted ID)")
	void testAddPet_DuplicatePersistedId_P4() {
		Owner owner = new Owner();
		Pet existingPet = createPet(1, "Leo");
		Pet duplicateIdPet = createPet(1, "Leo Clone");
		owner.addPet(existingPet);

		owner.addPet(duplicateIdPet);

		assertThat(owner.getPets()).hasSize(1).containsExactly(existingPet);
	}

	@Test
	@DisplayName("WB-addPet-P5: Path 1 -> 3 -> 5 -> 6 -> 5 -> 8 -> 9 (persisted pets with different IDs)")
	void testAddPet_DifferentPersistedId_P5() {
		Owner owner = new Owner();
		Pet existingPet = createPet(1, "Leo");
		Pet newPet = createPet(2, "Bella");
		owner.addPet(existingPet);

		owner.addPet(newPet);

		assertThat(owner.getPets()).hasSize(2).containsExactly(existingPet, newPet);
	}

	@Test
	@DisplayName("WB-addPet-P5b: Short-circuit branch in Node 6 when existingPet.isNew() is true")
	void testAddPet_ExistingPetIsNew_P5b() {
		Owner owner = new Owner();
		Pet existingUnsaved = createPet(null, "Milo");
		Pet incomingPersisted = createPet(2, "Bella");
		owner.addPet(existingUnsaved);

		owner.addPet(incomingPersisted);

		assertThat(owner.getPets()).hasSize(2).containsExactly(existingUnsaved, incomingPersisted);
	}

	@Test
	@DisplayName("WB-addPet-P5c: Short-circuit branch in Node 6 when incoming pet.isNew() is true")
	void testAddPet_IncomingPetIsNew_P5c() {
		Owner owner = new Owner();
		Pet existingPersisted = createPet(1, "Leo");
		Pet incomingUnsaved = createPet(null, "Milo");
		owner.addPet(existingPersisted);

		owner.addPet(incomingUnsaved);

		assertThat(owner.getPets()).hasSize(2).containsExactly(existingPersisted, incomingUnsaved);
	}

}
