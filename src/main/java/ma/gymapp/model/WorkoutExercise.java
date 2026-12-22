package ma.gymapp.model;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "WorkoutExercises")
public class WorkoutExercise implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "workoutPlanId", nullable = false)
    private WorkoutPlan workoutPlan;

    @ManyToOne(optional = false, cascade = CascadeType.PERSIST)
    @JoinColumn(name = "exerciseId", nullable = false)
    private Exercise exercise;

    @Column(nullable = false)
    private int sets;

    @Column(nullable = false)
    private int reps;

    @Column(nullable = false)
    private int orderIndex;

    @Column(nullable = false)
    private int restTimeSec;

    /** Jour d'entraînement dans la semaine du programme : 1 à daysPerWeek. */
    @Column(nullable = false)
    private int dayNumber = 1;

    /** Thème de la séance du jour, par exemple « Haut du corps ». */
    @Column(length = 100)
    private String dayFocus;

    public WorkoutExercise() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public WorkoutPlan getWorkoutPlan() { return workoutPlan; }
    public void setWorkoutPlan(WorkoutPlan workoutPlan) { this.workoutPlan = workoutPlan; }
    public Exercise getExercise() { return exercise; }
    public void setExercise(Exercise exercise) { this.exercise = exercise; }
    public int getSets() { return sets; }
    public void setSets(int sets) { this.sets = sets; }
    public int getReps() { return reps; }
    public void setReps(int reps) { this.reps = reps; }
    public int getOrderIndex() { return orderIndex; }
    public void setOrderIndex(int orderIndex) { this.orderIndex = orderIndex; }
    public int getRestTimeSec() { return restTimeSec; }
    public void setRestTimeSec(int restTimeSec) { this.restTimeSec = restTimeSec; }
    public int getDayNumber() { return dayNumber; }
    public void setDayNumber(int dayNumber) { this.dayNumber = dayNumber; }
    public String getDayFocus() { return dayFocus; }
    public void setDayFocus(String dayFocus) { this.dayFocus = dayFocus; }
}
