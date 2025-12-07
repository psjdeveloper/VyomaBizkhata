package com.android.vyomabizkhata

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BizKhataApp() }
    }
}

/* ---------------- DATA MODEL ---------------- */

data class InventoryItem(
    val itemName: String,
    val costPrice: Double,
    val sellingPrice: Double,
    val quantity: Int,
    val profitLoss: Double
)

/* ---------------- LOCAL STORAGE ---------------- */

object InventoryStorage {
    private const val PREF_NAME = "bizkhata_inventory"
    private const val KEY_DATA = "items"
    private val gson = Gson()

    fun save(context: Context, items: List<InventoryItem>) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val json = gson.toJson(items)
        prefs.edit().putString(KEY_DATA, json).apply()
    }

    fun load(context: Context): List<InventoryItem> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_DATA, null) ?: return emptyList()
        val type = object : TypeToken<List<InventoryItem>>() {}.type
        return try {
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}

/* ---------------- UI ---------------- */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BizKhataApp() {
    val context = LocalContext.current

    var items by remember { mutableStateOf<List<InventoryItem>>(emptyList()) }

    LaunchedEffect(Unit) {
        items = InventoryStorage.load(context)
    }

    fun save() = InventoryStorage.save(context, items)

    var name by remember { mutableStateOf("") }
    var cost by remember { mutableStateOf("") }
    var sell by remember { mutableStateOf("") }
    var qty by remember { mutableStateOf("") }

    val totalProfit = items.sumOf { it.profitLoss }

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            /* -------- HEADER -------- */
            Text(
                "📊 BizKhata",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            /* -------- SUMMARY -------- */
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Total Profit / Loss")
                    Text(
                        "₹$totalProfit",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (totalProfit >= 0) Color(0xFF2E7D32) else Color.Red
                    )
                }
            }

            /* -------- ADD ITEM -------- */
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Add Item", fontWeight = FontWeight.SemiBold)

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Item Name") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = cost,
                            onValueChange = { cost = it },
                            label = { Text("Cost ₹") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = sell,
                            onValueChange = { sell = it },
                            label = { Text("Sell ₹") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = qty,
                        onValueChange = { qty = it },
                        label = { Text("Quantity") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val cp = cost.toDoubleOrNull() ?: return@Button
                            val sp = sell.toDoubleOrNull() ?: return@Button
                            val q = qty.toIntOrNull() ?: return@Button
                            if (name.isBlank()) return@Button

                            items = items + InventoryItem(
                                name, cp, sp, q,
                                (sp - cp) * q
                            )
                            save()

                            name = ""
                            cost = ""
                            sell = ""
                            qty = ""
                        }
                    ) {
                        Text("Add Item")
                    }
                }
            }

            /* -------- LIST -------- */
            if (items.isEmpty()) {
                Text("No items added yet", color = Color.Gray)
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    itemsIndexed(items) { index, item ->
                        Card(shape = RoundedCornerShape(14.dp)) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(item.itemName, fontWeight = FontWeight.Bold)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Qty: ${item.quantity}")
                                    Text(
                                        "₹${item.profitLoss}",
                                        fontWeight = FontWeight.Medium,
                                        color = if (item.profitLoss >= 0)
                                            Color(0xFF2E7D32) else Color.Red
                                    )
                                }

                                Text(
                                    "Cost ₹${item.costPrice} → Sell ₹${item.sellingPrice}",
                                    style = MaterialTheme.typography.bodySmall
                                )

                                TextButton(onClick = {
                                    items = items.filterIndexed { i, _ -> i != index }
                                    save()
                                }) {
                                    Text("Delete", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
