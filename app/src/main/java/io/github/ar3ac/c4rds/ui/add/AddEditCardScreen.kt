package io.github.ar3ac.c4rds.ui.add

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import io.github.ar3ac.c4rds.R
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.ContentScale
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import coil.compose.AsyncImage
import androidx.compose.ui.platform.LocalContext
import io.github.ar3ac.c4rds.utils.BarcodeGenerator
import io.github.ar3ac.c4rds.utils.BrandHelper
import io.github.ar3ac.c4rds.utils.BrandInfo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditCardScreen(
    viewModel: AddEditViewModel,
    onSaveSuccess: (cardId: Long) -> Unit,
    onBackClick: () -> Unit,
    onScanClick: () -> Unit = {}
) {
    var showLogoMenu by remember { mutableStateOf(false) }
    var showBrandSelectorDialog by remember { mutableStateOf(false) }
    var showWebLogoSearchDialog by remember { mutableStateOf(false) }
    var expandedDropdown by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    // Rileva automaticamente se il nome attualmente digitato corrisponde a un logo conosciuto
    val currentBrandInfo = remember(viewModel.name, viewModel.customLogoPath) { 
        BrandHelper.getBrandInfo(viewModel.name, viewModel.customLogoPath) 
    }
    
    val context = LocalContext.current

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            viewModel.copyUriAndSetCustomLogo(context, uri)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (viewModel.isEditMode) stringResource(R.string.edit_card_title) else stringResource(R.string.new_card_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (viewModel.errorMessage != null) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = viewModel.errorMessage!!,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // Card name, with the logo button on the left
            OutlinedTextField(
                value = viewModel.name,
                onValueChange = {
                    viewModel.name = it
                    viewModel.errorMessage = null
                },
                label = { Text(stringResource(R.string.store_brand_name)) },
                placeholder = { Text(stringResource(R.string.store_brand_name_hint)) },
                leadingIcon = {
                    // Single entry point for the card logo: included brands, gallery or online search
                    Box {
                        IconButton(onClick = { showLogoMenu = true }) {
                            if (currentBrandInfo.iconResId != null || currentBrandInfo.localFilePath != null) {
                                Box(contentAlignment = Alignment.BottomEnd) {
                                    io.github.ar3ac.c4rds.ui.components.BrandIcon(
                                        brand = currentBrandInfo,
                                        contentDescription = stringResource(R.string.choose_logo),
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.padding(2.dp)
                                        )
                                    }
                                }
                            } else {
                                // Tinted so it reads as a button, unlike the decorative icons of the other fields
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AddPhotoAlternate,
                                        contentDescription = stringResource(R.string.choose_logo),
                                        modifier = Modifier.padding(7.dp)
                                    )
                                }
                            }
                        }
                        DropdownMenu(
                            expanded = showLogoMenu,
                            onDismissRequest = { showLogoMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.included_brands)) },
                                leadingIcon = { Icon(Icons.Default.Storefront, contentDescription = null) },
                                onClick = {
                                    showLogoMenu = false
                                    showBrandSelectorDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.choose_image_gallery)) },
                                leadingIcon = { Icon(Icons.Default.PhotoLibrary, contentDescription = null) },
                                onClick = {
                                    showLogoMenu = false
                                    galleryLauncher.launch("image/*")
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.search_logo_online)) },
                                leadingIcon = { Icon(Icons.Default.Language, contentDescription = null) },
                                onClick = {
                                    showLogoMenu = false
                                    showWebLogoSearchDialog = true
                                }
                            )
                            if (viewModel.customLogoPath != null) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.remove_custom_logo)) },
                                    leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) },
                                    onClick = {
                                        showLogoMenu = false
                                        viewModel.customLogoPath = null
                                    }
                                )
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                )
            )

            // Nickname / Note
            OutlinedTextField(
                value = viewModel.owner,
                onValueChange = { viewModel.owner = it },
                label = { Text(stringResource(R.string.nickname_notes)) },
                placeholder = { Text(stringResource(R.string.nickname_notes_hint)) },
                leadingIcon = {
                    Icon(Icons.Default.EditNote, contentDescription = null)
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                )
            )

            // Valore Barcode
            OutlinedTextField(
                value = viewModel.barcodeValue,
                onValueChange = {
                    viewModel.onBarcodeValueChanged(it)
                },
                label = { Text(stringResource(R.string.barcode_value)) },
                trailingIcon = {
                    IconButton(onClick = onScanClick) {
                        Icon(Icons.Default.QrCode, contentDescription = stringResource(R.string.scan_barcode))
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Done
                )
            )

            // Formato Barcode Dropdown Selector
            ExposedDropdownMenuBox(
                expanded = expandedDropdown,
                onExpandedChange = { expandedDropdown = !expandedDropdown }
            ) {
                OutlinedTextField(
                    value = viewModel.barcodeFormat,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.barcode_format)) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDropdown) },
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = expandedDropdown,
                    onDismissRequest = { expandedDropdown = false }
                ) {
                    BarcodeGenerator.supportedFormats.forEach { format ->
                        DropdownMenuItem(
                            text = { Text(format) },
                            onClick = {
                                viewModel.onFormatSelected(format)
                                expandedDropdown = false
                            }
                        )
                    }
                }
            }

            // Opzione Preferita Switch
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.favorite = !viewModel.favorite }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (viewModel.favorite) Icons.Default.Star else Icons.Outlined.StarOutline,
                            contentDescription = null,
                            tint = if (viewModel.favorite) Color(0xFFFFB800) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.mark_as_favorite),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                    Switch(
                        checked = viewModel.favorite,
                        onCheckedChange = { viewModel.favorite = it }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Pulsante Salva
            Button(
                onClick = {
                    viewModel.saveCard(context) { id ->
                        onSaveSuccess(id)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = stringResource(R.string.save_card_button),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        // Finestra di dialogo per cercare/selezionare rapidamente un supermercato con logo
        if (showBrandSelectorDialog) {
            BrandSelectorDialog(
                onDismiss = { showBrandSelectorDialog = false },
                onBrandSelected = { selectedBrand ->
                    viewModel.name = selectedBrand.brandName
                    // A custom logo would hide the brand the user has just picked
                    viewModel.customLogoPath = null
                    showBrandSelectorDialog = false
                }
            )
        }

        if (showWebLogoSearchDialog) {
            WebLogoSearchDialog(
                viewModel = viewModel,
                onDismiss = { showWebLogoSearchDialog = false },
                onLogoSelected = { logoUrl ->
                    viewModel.downloadAndSetCustomLogo(context, logoUrl)
                    showWebLogoSearchDialog = false
                }
            )
        }
    }
}

@Composable
fun BrandSelectorDialog(
    onDismiss: () -> Unit,
    onBrandSelected: (BrandInfo) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredList = remember(searchQuery) {
        val all = BrandHelper.getAllBrands()
        if (searchQuery.isBlank()) {
            all
        } else {
            all.filter {
                it.brandName.lowercase().contains(searchQuery.trim().lowercase())
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.select_brand_logo),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(stringResource(R.string.filter_brands_hint)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.cancel))
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                )

                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(filteredList) { brand ->
                        Surface(
                            onClick = { onBrandSelected(brand) },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(8.dp)
                            ) {
                                if (brand.iconResId != null || brand.localFilePath != null) {
                                    io.github.ar3ac.c4rds.ui.components.BrandIcon(
                                        brand = brand,
                                        contentDescription = brand.brandName,
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = brand.brandName,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebLogoSearchDialog(
    viewModel: AddEditViewModel,
    onDismiss: () -> Unit,
    onLogoSelected: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf(viewModel.name) }

    // Nothing is sent to the online services until the user taps "Search".
    var hasSearched by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.search_logo_web_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 500.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(stringResource(R.string.store_or_domain_hint)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.cancel))
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                )

                Button(
                    onClick = {
                        hasSearched = true
                        viewModel.searchWebLogos(searchQuery)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = searchQuery.isNotBlank() && !viewModel.isSearchingLogo
                ) {
                    Text(if (viewModel.isSearchingLogo) stringResource(R.string.searching) else stringResource(R.string.search_button))
                }
                
                Text(
                    stringResource(R.string.logo_search_privacy_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (!hasSearched) {
                    // No search requested yet: show neither results nor the "no results" text.
                } else if (viewModel.isSearchingLogo) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (viewModel.logoSearchResults.isEmpty()) {
                    Text(
                        stringResource(R.string.no_logo_results),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(viewModel.logoSearchResults) { result ->
                            Surface(
                                onClick = { onLogoSelected(result.logoUrl) },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(8.dp)
                                ) {
                                    AsyncImage(
                                        model = coil.request.ImageRequest.Builder(LocalContext.current)
                                            .data(result.logoUrl)
                                            .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = result.name,
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Fit
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = result.domain,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
