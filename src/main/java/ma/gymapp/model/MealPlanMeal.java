package ma.gymapp.model;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "MealPlanMeals")
public class MealPlanMeal implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "mealPlanId", nullable = false)
    private MealPlan mealPlan;

    @ManyToOne(optional = false, cascade = CascadeType.PERSIST)
    @JoinColumn(name = "mealId", nullable = false)
    private Meal meal;

    @Column(nullable = false)
    private int dayOfWeek;

    @Column(nullable = false, length = 30)
    private String timeOfDay;

    @Column(nullable = false)
    private int orderIndex;

    public MealPlanMeal() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public MealPlan getMealPlan() { return mealPlan; }
    public void setMealPlan(MealPlan mealPlan) { this.mealPlan = mealPlan; }
    public Meal getMeal() { return meal; }
    public void setMeal(Meal meal) { this.meal = meal; }
    public int getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(int dayOfWeek) { this.dayOfWeek = dayOfWeek; }
    public String getTimeOfDay() { return timeOfDay; }
    public void setTimeOfDay(String timeOfDay) { this.timeOfDay = timeOfDay; }
    public int getOrderIndex() { return orderIndex; }
    public void setOrderIndex(int orderIndex) { this.orderIndex = orderIndex; }
}
