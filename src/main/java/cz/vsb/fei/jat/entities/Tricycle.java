package cz.vsb.fei.jat.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Tricycle  extends MyEntity {

    @Version
    private long version;

    private String color;

    private boolean bell;

    private double wheelDiameter;

    @ManyToOne
    private Child owner;

}
