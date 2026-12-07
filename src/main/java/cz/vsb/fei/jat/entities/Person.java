package cz.vsb.fei.jat.entities;

import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Version;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@Entity
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Person  extends MyEntity{

    @Version
    private long version;

	private String name;
	@OneToMany(mappedBy = Person_.FOLLOW)
	private List<Person> followers;
	@ManyToOne
	private Person follow;

	public Person(String name) {
		this(name, null);
	}

	public Person(String name, Person follow) {
		super();
		this.name = name;
		this.follow = follow;
	}

}
