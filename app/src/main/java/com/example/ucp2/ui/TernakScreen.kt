package com.example.ucp2.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ucp2.Model.Katalog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TernakScreen() {
    // Initial sample data for UI display
    val sampleTernak = remember {
        mutableStateListOf(
            Katalog(
                id = 1,
                nama = "Sapi Limosin Super",
                jenis = "Sapi",
                umur = "2.5 Tahun",
                berat = 450.0,
                deskripsi = "Sapi limosin sehat, nafsu makan baik, cocok untuk penggemukan.",
                gambarUrl = "https://images.unsplash.com/photo-1546445317-29f4545f9d52?w=500"
            ),
            Katalog(
                id = 2,
                nama = "Kambing Etawa Jantan",
                jenis = "Kambing",
                umur = "1.5 Tahun",
                berat = 65.0,
                deskripsi = "Kambing etawa unggul, telinga panjang, sangat aktif.",
                gambarUrl = "https://images.unsplash.com/photo-1527153857715-3908f2bae5e8?w=500"
            ),
            Katalog(
                id = 3,
                nama = "Domba Garut Gagah",
                jenis = "Domba",
                umur = "2 Tahun",
                berat = 80.0,
                deskripsi = "Domba garut tanduk indah, bulu lebat dan sehat.",
                gambarUrl = "https://images.unsplash.com/photo-1484557052118-f32bd25b45b5?w=500"
            )
        )
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Semua") }
    var showDialog by remember { mutableStateOf(false) }
    var itemToEdit by remember { mutableStateOf<Katalog?>(null) }

    val categories = listOf("Semua", "Sapi", "Kambing", "Domba", "Ayam")

    val filteredList = sampleTernak.filter { item ->
        val matchCategory = selectedCategory == "Semua" || item.jenis.equals(selectedCategory, ignoreCase = true)
        val matchSearch = item.nama.contains(searchQuery, ignoreCase = true) ||
                item.jenis.contains(searchQuery, ignoreCase = true) ||
                (item.deskripsi?.contains(searchQuery, ignoreCase = true) == true)
        matchCategory && matchSearch
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Katalog TernakKU",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                        Text(
                            text = "Kelola data & foto hewan ternak",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    itemToEdit = null
                    showDialog = true
                },
                icon = { Icon(Icons.Default.Add, contentDescription = "Tambah") },
                text = { Text("Tambah Ternak") },
                containerColor = MaterialTheme.colorScheme.primary
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Cari ternak atau jenis...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Category Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {
                items(categories) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category) },
                        leadingIcon = if (selectedCategory == category) {
                            { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Item List
            if (filteredList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Pets,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Belum ada data ternak",
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 80.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filteredList, key = { it.id ?: it.hashCode() }) { ternak ->
                        TernakCard(
                            ternak = ternak,
                            onEdit = {
                                itemToEdit = ternak
                                showDialog = true
                            },
                            onDelete = {
                                sampleTernak.remove(ternak)
                            }
                        )
                    }
                }
            }
        }
    }

    if (showDialog) {
        TernakFormDialog(
            item = itemToEdit,
            onDismiss = { showDialog = false },
            onSave = { newItem ->
                if (itemToEdit == null) {
                    val newId = (sampleTernak.maxOfOrNull { it.id ?: 0 } ?: 0) + 1
                    sampleTernak.add(newItem.copy(id = newId))
                } else {
                    val index = sampleTernak.indexOfFirst { it.id == itemToEdit?.id }
                    if (index != -1) {
                        sampleTernak[index] = newItem.copy(id = itemToEdit?.id)
                    }
                }
                showDialog = false
            }
        )
    }
}

@Composable
fun TernakCard(
    ternak: Katalog,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column {
            // Image Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                if (!ternak.gambarUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = ternak.gambarUrl,
                        contentDescription = ternak.nama,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Pets,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tidak ada gambar",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Category Badge on top of image
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = CircleShape,
                    modifier = Modifier
                        .padding(12.dp)
                        .align(Alignment.TopEnd)
                ) {
                    Text(
                        text = ternak.jenis,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            // Body Details
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = ternak.nama,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row {
                        IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "Edit",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Delete",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (ternak.berat != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Scale,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${ternak.berat} kg",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    if (!ternak.umur.isNullOrBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Schedule,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = ternak.umur ?: "-",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                if (!ternak.deskripsi.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = ternak.deskripsi ?: "",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                }
            }
        }
    }
}

@Composable
fun TernakFormDialog(
    item: Katalog?,
    onDismiss: () -> Unit,
    onSave: (Katalog) -> Unit
) {
    var nama by remember { mutableStateOf(item?.nama ?: "") }
    var jenis by remember { mutableStateOf(item?.jenis ?: "Sapi") }
    var umur by remember { mutableStateOf(item?.umur ?: "") }
    var berat by remember { mutableStateOf(item?.berat?.toString() ?: "") }
    var deskripsi by remember { mutableStateOf(item?.deskripsi ?: "") }
    var gambarUrl by remember { mutableStateOf(item?.gambarUrl ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = if (item == null) "Tambah Ternak Baru" else "Edit Data Ternak")
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text("Nama Ternak") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = jenis,
                    onValueChange = { jenis = it },
                    label = { Text("Jenis (Sapi, Kambing, Domba, dll)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = berat,
                        onValueChange = { berat = it },
                        label = { Text("Berat (kg)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = umur,
                        onValueChange = { umur = it },
                        label = { Text("Umur") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = gambarUrl,
                    onValueChange = { gambarUrl = it },
                    label = { Text("URL Gambar (Opsional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = deskripsi,
                    onValueChange = { deskripsi = it },
                    label = { Text("Deskripsi") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val newItem = Katalog(
                        id = item?.id,
                        nama = nama.ifBlank { "Ternak" },
                        jenis = jenis.ifBlank { "Lainnya" },
                        umur = umur.ifBlank { null },
                        berat = berat.toDoubleOrNull(),
                        deskripsi = deskripsi.ifBlank { null },
                        gambarUrl = gambarUrl.ifBlank { null }
                    )
                    onSave(newItem)
                }
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
