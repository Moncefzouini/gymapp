package ma.gymapp.model;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "MealFoodItems")
public class MealFoodItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "mealId", nullable = false)
    private Meal meal;

    @ManyToOne(optional = false, cascade = CascadeType.PERSIST)
    @JoinColumn(name = "foodItemId", nullable = false)
    private FoodItem foodItem;

    @Column(nullable = false)
    private float quantity;

    @Column(nullable = false, length = 20)
    private String unit;

    public MealFoodItem() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Meal getMeal() { return meal; }
    public void setMeal(Meal meal) { this.meal = meal; }
    public FoodItem getFoodItem() { return foodItem; }
    public void setFoodItem(FoodItem foodItem) { this.foodItem = foodItem; }
    public float getQuantity() { return quantity; }
    public void setQuantity(float quantity) { this.quantity = quantity; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
}
