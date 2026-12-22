package ma.gymapp.model;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "NutritionInfo")
public class NutritionInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne(optional = false)
    @JoinColumn(name = "foodItemId", nullable = false, unique = true)
    private FoodItem foodItem;

    @Column(nullable = false)
    private float calories;

    @Column(nullable = false)
    private float protein;

    @Column(nullable = false)
    private float carbs;

    @Column(nullable = false)
    private float fats;

    @Column(nullable = false)
    private float fiber;

    public NutritionInfo() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public FoodItem getFoodItem() { return foodItem; }
    public void setFoodItem(FoodItem foodItem) { this.foodItem = foodItem; }
    public float getCalories() { return calories; }
    public void setCalories(float calories) { this.calories = calories; }
    public float getProtein() { return protein; }
    public void setProtein(float protein) { this.protein = protein; }
    public float getCarbs() { return carbs; }
    public void setCarbs(float carbs) { this.carbs = carbs; }
    public float getFats() { return fats; }
    public void setFats(float fats) { this.fats = fats; }
    public float getFiber() { return fiber; }
    public void setFiber(float fiber) { this.fiber = fiber; }
}
