package vetclinic;

import jakarta.persistence.*;

@Entity
@Table(name = "pet")
public class Pet {

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Integer getSpeciesId() {
        return speciesId;
    }


    public Integer getOwnerId() {
        return ownerId;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String name;
    @Column(name = "species_id")
    private Integer speciesId;

    @Column(name = "owner_id")
    private Integer ownerId;

    public Pet() {
    }
}