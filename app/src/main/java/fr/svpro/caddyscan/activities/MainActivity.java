package fr.svpro.caddyscan.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import fr.svpro.caddyscan.R;
import fr.svpro.caddyscan.adapters.GroupedProductAdapter;
import fr.svpro.caddyscan.adapters.ProductAdapter;
import fr.svpro.caddyscan.database.AppDatabase;
import fr.svpro.caddyscan.models.OpenFoodFactsResponse;
import fr.svpro.caddyscan.models.Product;
import fr.svpro.caddyscan.utils.BackupManager;
import fr.svpro.caddyscan.utils.RetrofitClient;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity
        implements ProductAdapter.OnProductClickListener {

    private RecyclerView              recyclerView;
    private GroupedProductAdapter     adapter;
    private TextView                  tvEmpty;
    private CircularProgressIndicator progressIndicator;
    private SwipeRefreshLayout swipeRefresh;
    private AppDatabase               database;
    private ExecutorService           executor;

    /** true = tri par groupe / false = tri par date */
    private boolean groupedMode = true;

    // ── Launchers ──────────────────────────────────────────────────────────

    private final ActivityResultLauncher<Intent> scannerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String barcode = result.getData().getStringExtra(ScannerActivity.EXTRA_BARCODE);
                    if (barcode != null) fetchProductInfo(barcode);
                }
            });

    private final ActivityResultLauncher<Intent> editLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) loadProducts();
            });

    private final ActivityResultLauncher<Intent> addLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String barcode = result.getData().getStringExtra(AddProductActivity.RESULT_BARCODE);
                    loadProducts();
                    if (barcode != null) {
                        executor.execute(() -> {
                            Product p = database.productDao().getProductByBarcode(barcode);
                            if (p != null) runOnUiThread(() -> openProductDetail(p));
                        });
                    }
                }
            });

    private final ActivityResultLauncher<Intent> exportLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) performExport(uri);
                }
            });

    private final ActivityResultLauncher<Intent> importLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) performImport(uri);
                }
            });

    // ── Lifecycle ──────────────────────────────────────────────────────────

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        recyclerView      = findViewById(R.id.recyclerView);
        tvEmpty           = findViewById(R.id.tvEmpty);
        progressIndicator = findViewById(R.id.progressIndicator);
        swipeRefresh      = findViewById(R.id.swipeRefresh);
        ExtendedFloatingActionButton fabScan = findViewById(R.id.fabScan);

        database = AppDatabase.getInstance(this);
        executor = Executors.newSingleThreadExecutor();

        adapter = new GroupedProductAdapter(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        fabScan.setOnClickListener(v ->
                scannerLauncher.launch(new Intent(this, ScannerActivity.class)));

        swipeRefresh.setColorSchemeResources(R.color.primary);
        swipeRefresh.setOnRefreshListener(() -> loadProducts());

        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override public void onScrolled(RecyclerView rv, int dx, int dy) {
                if (dy > 8) fabScan.shrink(); else if (dy < -8) fabScan.extend();
            }
        });

        loadProducts();
    }

    // ── Data ───────────────────────────────────────────────────────────────

    private void loadProducts() {
        executor.execute(() -> {
            List<Product> products = groupedMode
                    ? database.productDao().getAllProductsGrouped()
                    : database.productDao().getAllProducts();
            runOnUiThread(() -> {
                adapter.setProducts(products);
                updateEmptyState(products.isEmpty());
                swipeRefresh.setRefreshing(false);
                // Refresh sort icon title
                invalidateOptionsMenu();
            });
        });
    }

    private void fetchProductInfo(String barcode) {
        progressIndicator.setVisibility(View.VISIBLE);
        executor.execute(() -> {
            Product existing = database.productDao().getProductByBarcode(barcode);
            if (existing != null) {
                runOnUiThread(() -> {
                    progressIndicator.setVisibility(View.GONE);
                    Toast.makeText(this, getString(R.string.product_already_in_list), Toast.LENGTH_SHORT).show();
                    openProductDetail(existing);
                });
                return;
            }
            runOnUiThread(() ->
                RetrofitClient.getInstance().getApi().getProduct(barcode)
                    .enqueue(new Callback<OpenFoodFactsResponse>() {
                        @Override
                        public void onResponse(Call<OpenFoodFactsResponse> call,
                                               Response<OpenFoodFactsResponse> response) {
                            progressIndicator.setVisibility(View.GONE);
                            Product product = new Product(barcode);
                            if (response.isSuccessful() && response.body() != null
                                    && response.body().getStatus() == 1) {
                                OpenFoodFactsResponse.ProductData d = response.body().getProduct();
                                product.setName(d.getProductName());
                                product.setBrand(d.getBrands());
                                product.setQuantity(d.getQuantity());
                                product.setImageUrl(d.getImageUrl());
                                product.setCategories(d.getCategories());
                                product.setNutriscore(d.getNutriscoreGrade());
                                product.setIngredients(d.getIngredientsText());
                            } else {
                                Toast.makeText(MainActivity.this,
                                        getString(R.string.product_not_found),
                                        Toast.LENGTH_LONG).show();
                            }
                            saveProduct(product);
                        }
                        @Override
                        public void onFailure(Call<OpenFoodFactsResponse> call, Throwable t) {
                            progressIndicator.setVisibility(View.GONE);
                            Toast.makeText(MainActivity.this,
                                    "Erreur réseau : " + t.getMessage(), Toast.LENGTH_SHORT).show();
                            saveProduct(new Product(barcode));
                        }
                    })
            );
        });
    }

    private void saveProduct(Product product) {
        executor.execute(() -> {
            database.productDao().insert(product);
            List<Product> products = groupedMode
                    ? database.productDao().getAllProductsGrouped()
                    : database.productDao().getAllProducts();
            runOnUiThread(() -> {
                adapter.setProducts(products);
                updateEmptyState(false);
                Toast.makeText(this, getString(R.string.product_added), Toast.LENGTH_SHORT).show();
                if (product.getName() == null || product.getName().isEmpty())
                    openProductEdit(product);
                else
                    openProductDetail(product);
            });
        });
    }

    // ── Export / Import ────────────────────────────────────────────────────

    private void startExport() {
        executor.execute(() -> {
            int count = database.productDao().getCount();
            runOnUiThread(() -> {
                if (count == 0) { Toast.makeText(this, getString(R.string.export_empty), Toast.LENGTH_SHORT).show(); return; }
                Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("application/json");
                intent.putExtra(Intent.EXTRA_TITLE, BackupManager.generateFileName());
                exportLauncher.launch(intent);
            });
        });
    }

    private void performExport(Uri uri) {
        progressIndicator.setVisibility(View.VISIBLE);
        executor.execute(() -> {
            List<Product> products = database.productDao().getAllProducts();
            BackupManager.exportToUri(this, uri, products, new BackupManager.ExportCallback() {
                @Override public void onSuccess(int count) {
                    runOnUiThread(() -> {
                        progressIndicator.setVisibility(View.GONE);
                        new AlertDialog.Builder(MainActivity.this)
                                .setTitle(getString(R.string.export_success_title))
                                .setMessage(count + " produit(s) exporté(s).")
                                .setPositiveButton("OK", null).show();
                    });
                }
                @Override public void onError(String msg) {
                    runOnUiThread(() -> { progressIndicator.setVisibility(View.GONE); showError(getString(R.string.export_error_title), msg); });
                }
            });
        });
    }

    private void startImport() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"application/json", "text/plain", "*/*"});
        importLauncher.launch(intent);
    }

    private void performImport(Uri uri) {
        progressIndicator.setVisibility(View.VISIBLE);
        BackupManager.parseImport(this, uri, new BackupManager.ParseCallback() {
            @Override public void onSuccess(List<Product> incoming) {
                executor.execute(() -> {
                    List<String> existing = database.productDao().getAllProducts()
                            .stream().map(Product::getBarcode).collect(Collectors.toList());
                    int imp = 0, skip = 0;
                    for (Product p : incoming) {
                        if (existing.contains(p.getBarcode())) skip++;
                        else { database.productDao().insert(p); imp++; }
                    }
                    final int fi = imp, fs = skip;
                    List<Product> updated = groupedMode
                            ? database.productDao().getAllProductsGrouped()
                            : database.productDao().getAllProducts();
                    runOnUiThread(() -> {
                        progressIndicator.setVisibility(View.GONE);
                        adapter.setProducts(updated);
                        updateEmptyState(updated.isEmpty());
                        String msg = fi + " produit(s) importé(s).";
                        if (fs > 0) msg += "\n" + fs + " doublon(s) ignoré(s).";
                        new AlertDialog.Builder(MainActivity.this)
                                .setTitle(getString(R.string.import_success_title)).setMessage(msg)
                                .setPositiveButton("OK", null).show();
                    });
                });
            }
            @Override public void onError(String msg) {
                runOnUiThread(() -> { progressIndicator.setVisibility(View.GONE); showError(getString(R.string.import_error_title), msg); });
            }
        });
    }

    // ── Navigation ─────────────────────────────────────────────────────────

    private void openProductDetail(Product product) {
        Intent i = new Intent(this, ProductDetailActivity.class);
        i.putExtra(ProductDetailActivity.EXTRA_BARCODE, product.getBarcode());
        startActivity(i);
    }

    private void openProductEdit(Product product) {
        Intent i = new Intent(this, EditProductActivity.class);
        i.putExtra(EditProductActivity.EXTRA_BARCODE, product.getBarcode());
        editLauncher.launch(i);
    }

    private void updateEmptyState(boolean empty) {
        tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    private void showError(String title, String msg) {
        new AlertDialog.Builder(this).setTitle(title).setMessage(msg)
                .setPositiveButton("OK", null).show();
    }

    // ── Adapter callbacks ──────────────────────────────────────────────────

    @Override public void onProductClick(Product product)  { openProductDetail(product); }
    @Override public void onProductEdit(Product product)   { openProductEdit(product); }

    @Override
    public void onProductDelete(Product product) {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.dialog_delete_title))
                .setMessage("Supprimer « " + product.getDisplayName() + " » ?")
                .setPositiveButton(getString(R.string.dialog_delete_title), (d, w) -> executor.execute(() -> {
                    database.productDao().delete(product);
                    List<Product> products = groupedMode
                            ? database.productDao().getAllProductsGrouped()
                            : database.productDao().getAllProducts();
                    runOnUiThread(() -> { adapter.setProducts(products); updateEmptyState(products.isEmpty()); });
                }))
                .setNegativeButton(getString(R.string.action_cancel), null).show();
    }

    // ── Menu ───────────────────────────────────────────────────────────────

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        // Update sort toggle icon title dynamically
        MenuItem sortItem = menu.findItem(R.id.action_sort);
        if (sortItem != null)
            sortItem.setTitle(groupedMode ? getString(R.string.action_sort_by_date) : getString(R.string.action_sort_by_group));
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_add) {
            addLauncher.launch(new Intent(this, AddProductActivity.class));
            return true;
        }
        if (id == R.id.action_sort) {
            groupedMode = !groupedMode;
            item.setTitle(groupedMode ? getString(R.string.action_sort_by_date) : getString(R.string.action_sort_by_group));
            loadProducts();
            return true;
        }
        if (id == R.id.action_export) { startExport(); return true; }
        if (id == R.id.action_import) {
            new AlertDialog.Builder(this)
                    .setTitle(getString(R.string.import_dialog_title))
                    .setMessage(getString(R.string.import_dialog_message))
                    .setPositiveButton(getString(R.string.action_choose_file), (d, w) -> startImport())
                    .setNegativeButton(getString(R.string.action_cancel), null).show();
            return true;
        }
        if (id == R.id.action_clear) {
            new AlertDialog.Builder(this)
                    .setTitle(getString(R.string.dialog_delete_all_title)).setMessage(getString(R.string.dialog_delete_all_message))
                    .setPositiveButton(getString(R.string.action_delete_all), (d, w) -> executor.execute(() -> {
                        database.productDao().deleteAll();
                        runOnUiThread(() -> { adapter.setProducts(new ArrayList<>()); updateEmptyState(true); });
                    }))
                    .setNegativeButton(getString(R.string.action_cancel), null).show();
            return true;
        }
        if (id == R.id.action_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override protected void onDestroy() { super.onDestroy(); executor.shutdown(); }
}
