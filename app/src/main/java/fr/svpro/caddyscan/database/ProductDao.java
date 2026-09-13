package fr.svpro.caddyscan.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import fr.svpro.caddyscan.models.Product;

import java.util.List;

@Dao
public interface ProductDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Product product);

    @Update
    void update(Product product);

    @Delete
    void delete(Product product);

    /** Tous les produits, triés par groupe puis nom */
    @Query("SELECT * FROM products ORDER BY " +
           "CASE WHEN `group` IS NULL OR `group` = '' THEN 1 ELSE 0 END, " +
           "LOWER(`group`) ASC, LOWER(name) ASC")
    List<Product> getAllProductsGrouped();

    /** Tous les produits, tri par date (vue non groupée) */
    @Query("SELECT * FROM products ORDER BY scannedAt DESC")
    List<Product> getAllProducts();

    @Query("SELECT * FROM products WHERE barcode = :barcode LIMIT 1")
    Product getProductByBarcode(String barcode);

    /** Liste distincte des groupes existants (pour l'auto-complétion) */
    @Query("SELECT DISTINCT `group` FROM products " +
           "WHERE `group` IS NOT NULL AND `group` != '' " +
           "ORDER BY LOWER(`group`) ASC")
    List<String> getDistinctGroups();

    @Query("DELETE FROM products")
    void deleteAll();

    @Query("SELECT COUNT(*) FROM products")
    int getCount();
}
