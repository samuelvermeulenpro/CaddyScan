package fr.svpro.caddyscan.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.annotation.NonNull;

@Entity(tableName = "products")
public class Product {

    @PrimaryKey
    @NonNull
    private String barcode;

    private String name;
    private String brand;
    private String quantity;
    private String imageUrl;
    private String categories;
    private String nutriscore;
    private String ingredients;
    private String group;       // ← nouveau champ de classement
    private long   scannedAt;

    public Product(@NonNull String barcode) {
        this.barcode   = barcode;
        this.scannedAt = System.currentTimeMillis();
    }

    @NonNull public String getBarcode()  { return barcode; }
    public void setBarcode(@NonNull String b) { this.barcode = b; }

    public String getName()      { return name; }
    public void   setName(String v)  { this.name = v; }

    public String getBrand()     { return brand; }
    public void   setBrand(String v) { this.brand = v; }

    public String getQuantity()  { return quantity; }
    public void   setQuantity(String v) { this.quantity = v; }

    public String getImageUrl()  { return imageUrl; }
    public void   setImageUrl(String v) { this.imageUrl = v; }

    public String getCategories(){ return categories; }
    public void   setCategories(String v) { this.categories = v; }

    public String getNutriscore(){ return nutriscore; }
    public void   setNutriscore(String v) { this.nutriscore = v; }

    public String getIngredients(){ return ingredients; }
    public void   setIngredients(String v) { this.ingredients = v; }

    public String getGroup()     { return group; }
    public void   setGroup(String v) { this.group = v; }

    public long   getScannedAt() { return scannedAt; }
    public void   setScannedAt(long v) { this.scannedAt = v; }

    public String getDisplayName() {
        if (name != null && !name.isEmpty()) return name;
        return "Produit inconnu (" + barcode + ")";
    }

    /** Groupe affiché — "Sans groupe" si non défini */
    public String getGroupOrDefault() {
        return (group != null && !group.isEmpty()) ? group : "Sans groupe";
    }
}
