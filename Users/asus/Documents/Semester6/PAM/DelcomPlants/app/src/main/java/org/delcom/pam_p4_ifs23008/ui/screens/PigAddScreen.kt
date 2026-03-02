package org.delcom.pam_p4_ifs23008.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import org.delcom.pam_p4_ifs23008.R
import org.delcom.pam_p4_ifs23008.helper.AlertHelper
import org.delcom.pam_p4_ifs23008.helper.AlertState
import org.delcom.pam_p4_ifs23008.helper.AlertType
import org.delcom.pam_p4_ifs23008.helper.ConstHelper
import org.delcom.pam_p4_ifs23008.helper.RouteHelper
import org.delcom.pam_p4_ifs23008.helper.SuspendHelper
import org.delcom.pam_p4_ifs23008.helper.SuspendHelper.SnackBarType
import org.delcom.pam_p4_ifs23008.helper.ToolsHelper.toRequestBodyText
import org.delcom.pam_p4_ifs23008.helper.ToolsHelper.uriToMultipart
import org.delcom.pam_p4_ifs23008.ui.components.BottomNavComponent
import org.delcom.pam_p4_ifs23008.ui.components.LoadingUI
import org.delcom.pam_p4_ifs23008.ui.components.TopAppBarComponent
import org.delcom.pam_p4_ifs23008.ui.viewmodels.PigActionUIState
import org.delcom.pam_p4_ifs23008.ui.viewmodels.PigViewModel

@Composable
fun PigAddScreen(
    navController: NavHostController,
    snackbarHost: SnackbarHostState,
    pigViewModel: PigViewModel
) {
    val uiStatePig by pigViewModel.uiState.collectAsState()
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        uiStatePig.pigAction = PigActionUIState.Loading
    }

    fun onSave(
        context: Context,
        nama: String,
        asalPerkembangan: String,
        ciriCiri: String,
        keunggulan: String,
        file: Uri
    ) {
        isLoading = true
        pigViewModel.postPig(
            nama = nama.toRequestBodyText(),
            asalPerkembangan = asalPerkembangan.toRequestBodyText(),
            ciriCiri = ciriCiri.toRequestBodyText(),
            keunggulan = keunggulan.toRequestBodyText(),
            file = uriToMultipart(context, file, "file")
        )
    }

    LaunchedEffect(uiStatePig.pigAction) {
        when (val state = uiStatePig.pigAction) {
            is PigActionUIState.Success -> {
                SuspendHelper.showSnackBar(snackbarHost, SnackBarType.SUCCESS, state.message)
                RouteHelper.to(navController, ConstHelper.RouteNames.Pigs.path, true)
                isLoading = false
            }
            is PigActionUIState.Error -> {
                SuspendHelper.showSnackBar(snackbarHost, SnackBarType.ERROR, state.message)
                isLoading = false
            }
            else -> {}
        }
    }

    if (isLoading) {
        LoadingUI()
        return
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBarComponent(navController = navController, title = "Tambah Data Pig", showBackButton = true)
        Box(modifier = Modifier.weight(1f)) {
            PigAddUI(onSave = ::onSave)
        }
        BottomNavComponent(navController = navController)
    }
}

@Composable
fun PigAddUI(
    onSave: (Context, String, String, String, String, Uri) -> Unit
) {
    val alertState = remember { mutableStateOf(AlertState()) }
    var dataFile by remember { mutableStateOf<Uri?>(null) }
    var dataNama by remember { mutableStateOf("") }
    var dataAsalPerkembangan by remember { mutableStateOf("") }
    var dataCiriCiri by remember { mutableStateOf("") }
    var dataKeunggulan by remember { mutableStateOf("") }
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    val asalFocus = remember { FocusRequester() }
    val ciriFocus = remember { FocusRequester() }
    val keunggulanFocus = remember { FocusRequester() }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? -> dataFile = uri }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .clickable {
                        imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                contentAlignment = Alignment.Center
            ) {
                if (dataFile != null) {
                    AsyncImage(
                        model = dataFile,
                        contentDescription = "Pratinjau Gambar",
                        placeholder = painterResource(R.drawable.img_placeholder),
                        error = painterResource(R.drawable.img_placeholder),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(text = "Pilih Gambar", color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Tap untuk mengganti gambar", style = MaterialTheme.typography.bodySmall)
        }

        PigTextField(value = dataNama, onValueChange = { dataNama = it }, label = "Nama",
            imeAction = ImeAction.Next, onImeAction = { asalFocus.requestFocus() })

        PigTextField(value = dataAsalPerkembangan, onValueChange = { dataAsalPerkembangan = it },
            label = "Asal Perkembangan", isMultiline = true,
            modifier = Modifier.focusRequester(asalFocus),
            imeAction = ImeAction.Next, onImeAction = { ciriFocus.requestFocus() })

        PigTextField(value = dataCiriCiri, onValueChange = { dataCiriCiri = it },
            label = "Ciri-Ciri", isMultiline = true,
            modifier = Modifier.focusRequester(ciriFocus),
            imeAction = ImeAction.Next, onImeAction = { keunggulanFocus.requestFocus() })

        PigTextField(value = dataKeunggulan, onValueChange = { dataKeunggulan = it },
            label = "Keunggulan", isMultiline = true,
            modifier = Modifier.focusRequester(keunggulanFocus),
            imeAction = ImeAction.Done, onImeAction = { focusManager.clearFocus() })

        Spacer(modifier = Modifier.height(64.dp))
    }

    Box(modifier = Modifier.fillMaxSize()) {
        FloatingActionButton(
            onClick = {
                if (dataFile == null) {
                    AlertHelper.show(alertState, AlertType.ERROR, "Gambar tidak boleh kosong!")
                    return@FloatingActionButton
                }
                if (dataNama.isEmpty()) { AlertHelper.show(alertState, AlertType.ERROR, "Nama tidak boleh kosong!"); return@FloatingActionButton }
                if (dataAsalPerkembangan.isEmpty()) { AlertHelper.show(alertState, AlertType.ERROR, "Asal perkembangan tidak boleh kosong!"); return@FloatingActionButton }
                if (dataCiriCiri.isEmpty()) { AlertHelper.show(alertState, AlertType.ERROR, "Ciri-ciri tidak boleh kosong!"); return@FloatingActionButton }
                if (dataKeunggulan.isEmpty()) { AlertHelper.show(alertState, AlertType.ERROR, "Keunggulan tidak boleh kosong!"); return@FloatingActionButton }
                onSave(context, dataNama, dataAsalPerkembangan, dataCiriCiri, dataKeunggulan, dataFile!!)
            },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Icon(imageVector = Icons.Default.Save, contentDescription = "Simpan Data")
        }
    }

    if (alertState.value.isVisible) {
        AlertDialog(
            onDismissRequest = { AlertHelper.dismiss(alertState) },
            title = { Text(alertState.value.type.title) },
            text = { Text(alertState.value.message) },
            confirmButton = {
                TextButton(onClick = { AlertHelper.dismiss(alertState) }) { Text("OK") }
            }
        )
    }
}

@Composable
fun PigTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    isMultiline: Boolean = false,
    modifier: Modifier = Modifier,
    imeAction: ImeAction = ImeAction.Done,
    onImeAction: () -> Unit = {}
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
            unfocusedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
            focusedBorderColor = MaterialTheme.colorScheme.primaryContainer,
            cursorColor = MaterialTheme.colorScheme.primaryContainer,
            unfocusedBorderColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        label = { Text(text = label, color = MaterialTheme.colorScheme.onPrimaryContainer) },
        modifier = if (isMultiline) modifier.fillMaxWidth().height(120.dp) else modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = imeAction),
        keyboardActions = KeyboardActions(
            onNext = { onImeAction() },
            onDone = { onImeAction() }
        ),
        maxLines = if (isMultiline) 5 else 1,
        minLines = if (isMultiline) 3 else 1
    )
}

