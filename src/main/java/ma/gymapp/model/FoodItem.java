package ma.gymapp.model;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "FoodItems")
public class FoodItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false)
    private float quantityPerUnit;

    @Column(nullable = false, length = 20)
    private String unit;

    @OneToOne(mappedBy = "foodItem", cascade = CascadeType.ALL, orphanRemoval = true)
    private NutritionInfo nutritionInfo;

    public FoodItem() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public float getQuantityPerUnit() { return quantityPerUnit; }
    public void setQuantityPerUnit(float quantityPerUnit) { this.quantityPerUnit = quantityPerUnit; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public NutritionInfo getNutritionInfo() { return nutritionInfo; }
    public void setNutritionInfo(NutritionInfo nutritionInfo) { this.nutritionInfo = nutritionInfo; }
}
