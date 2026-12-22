package ma.gymapp.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "ProgressTracker")
public class ProgressTracker implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "userId", nullable = false)
    private User user;

    @Temporal(TemporalType.DATE)
    @Column(name = "entryDate", nullable = false)
    private Date date;

    @Column(nullable = false)
    private float weight;

    @Column(nullable = false)
    private int caloriesConsumed;

    @Column(nullable = false)
    private int workoutsCompleted;

    @Column(nullable = false, length = 500)
    private String notes;

    public ProgressTracker() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }
    public float getWeight() { return weight; }
    public void setWeight(float weight) { this.weight = weight; }
    public int getCaloriesConsumed() { return caloriesConsumed; }
    public void setCaloriesConsumed(int caloriesConsumed) { this.caloriesConsumed = caloriesConsumed; }
    public int getWorkoutsCompleted() { return workoutsCompleted; }
    public void setWorkoutsCompleted(int workoutsCompleted) { this.workoutsCompleted = workoutsCompleted; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
