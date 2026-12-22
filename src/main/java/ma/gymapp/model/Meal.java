package ma.gymapp.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Meals")
public class Meal implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 30)
    private String mealType;

    @Column(nullable = false)
    private int calories;

    @OneToMany(mappedBy = "meal", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MealFoodItem> foodItems = new ArrayList<>();

    public Meal() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getMealType() { return mealType; }
    public void setMealType(String mealType) { this.mealType = mealType; }
    public int getCalories() { return calories; }
    public void setCalories(int calories) { this.calories = calories; }
    public List<MealFoodItem> getFoodItems() { return foodItems; }
    public void setFoodItems(List<MealFoodItem> foodItems) { this.foodItems = foodItems; }
}
