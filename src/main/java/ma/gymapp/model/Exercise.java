package ma.gymapp.model;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "Exercises")
public class Exercise implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 100)
    private String muscleGroup;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(nullable = false)
    private int defaultSets;

    @Column(nullable = false)
    private int defaultReps;

    @Column(nullable = false)
    private float caloriesPerRep;

    public Exercise() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getMuscleGroup() { return muscleGroup; }
    public void setMuscleGroup(String muscleGroup) { this.muscleGroup = muscleGroup; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getDefaultSets() { return defaultSets; }
    public void setDefaultSets(int defaultSets) { this.defaultSets = defaultSets; }
    public int getDefaultReps() { return defaultReps; }
    public void setDefaultReps(int defaultReps) { this.defaultReps = defaultReps; }
    public float getCaloriesPerRep() { return caloriesPerRep; }
    public void setCaloriesPerRep(float caloriesPerRep) { this.caloriesPerRep = caloriesPerRep; }
}
