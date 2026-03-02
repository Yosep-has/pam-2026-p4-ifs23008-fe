package org.delcom.pam_p4_ifs23008.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import org.delcom.pam_p4_ifs23008.R
import org.delcom.pam_p4_ifs23008.helper.ConstHelper
import org.delcom.pam_p4_ifs23008.helper.RouteHelper
import org.delcom.pam_p4_ifs23008.helper.SuspendHelper
import org.delcom.pam_p4_ifs23008.helper.SuspendHelper.SnackBarType
import org.delcom.pam_p4_ifs23008.helper.ToolsHelper
import org.delcom.pam_p4_ifs23008.network.plants.data.ResponsePigData
import org.delcom.pam_p4_ifs23008.ui.components.BottomDialog
import org.delcom.pam_p4_ifs23008.ui.components.BottomDialogType
import org.delcom.pam_p4_ifs23008.ui.components.BottomNavComponent
import org.delcom.pam_p4_ifs23008.ui.components.LoadingUI
import org.delcom.pam_p4_ifs23008.ui.components.TopAppBarComponent
import org.delcom.pam_p4_ifs23008.ui.components.TopAppBarMenuItem
import org.delcom.pam_p4_ifs23008.ui.viewmodels.PigActionUIState
import org.delcom.pam_p4_ifs23008.ui.viewmodels.PigUIState
import org.delcom.pam_p4_ifs23008.ui.viewmodels.PigViewModel

@Composable
fun PigDetailScreen(
    navController: NavHostController,
    snackbarHost: SnackbarHostState,
    pigViewModel: PigViewModel,
    pigId: String
) {
    val uiStatePig by pigViewModel.uiState.collectAsState()
    var isLoading by remember { mutableStateOf(false) }
    var isConfirmDelete by remember { mutableStateOf(false) }
    var pig by remember { mutableStateOf<ResponsePigData?>(null) }

    LaunchedEffect(Unit) {
        isLoading = true
        uiStatePig.pigAction = PigActionUIState.Loading
        uiStatePig.pig = PigUIState.Loading
        pigViewModel.getPigById(pigId)
    }

    LaunchedEffect(uiStatePig.pig) {
        if (uiStatePig.pig !is PigUIState.Loading) {
            if (uiStatePig.pig is PigUIState.Success) {
                pig = (uiStatePig.pig as PigUIState.Success).data
                isLoading = false
            } else {
                RouteHelper.back(navController)
            }
        }
    }

    fun onDelete() {
        isLoading = true
        pigViewModel.deletePig(pigId)
    }

    LaunchedEffect(uiStatePig.pigAction) {
        when (val state = uiStatePig.pigAction) {
            is PigActionUIState.Success -> {
                SuspendHelper.showSnackBar(snackbarHost, SnackBarType.SUCCESS, state.message)
                RouteHelper.to(navController, ConstHelper.RouteNames.Pigs.path, true)
                uiStatePig.pig = PigUIState.Loading
                isLoading = false
            }
            is PigActionUIState.Error -> {
                SuspendHelper.showSnackBar(snackbarHost, SnackBarType.ERROR, state.message)
                isLoading = false
            }
            else -> {}
        }
    }

    if (isLoading || pig == null) {
        LoadingUI()
        return
    }

    val detailMenuItems = listOf(
        TopAppBarMenuItem(
            text = "Ubah Data",
            icon = Icons.Filled.Edit,
            route = null,
            onClick = {
                RouteHelper.to(
                    navController,
                    ConstHelper.RouteNames.PigsEdit.path.replace("{pigId}", pig!!.id)
                )
            }
        ),
        TopAppBarMenuItem(
            text = "Hapus Data",
            icon = Icons.Filled.Delete,
            route = null,
            onClick = { isConfirmDelete = true }
        ),
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBarComponent(
            navController = navController,
            title = pig!!.nama,
            showBackButton = true,
            customMenuItems = detailMenuItems
        )
        Box(modifier = Modifier.weight(1f)) {
            PigDetailUI(pig = pig!!)
            BottomDialog(
                type = BottomDialogType.ERROR,
                show = isConfirmDelete,
                onDismiss = { isConfirmDelete = false },
                title = "Konfirmasi Hapus Data",
                message = "Apakah Anda yakin ingin menghapus data ini?",
                confirmText = "Ya, Hapus",
                onConfirm = { onDelete() },
                cancelText = "Batal",
                destructiveAction = true
            )
        }
        BottomNavComponent(navController = navController)
    }
}

@Composable
fun PigDetailUI(pig: ResponsePigData) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 16.dp)
        ) {
            AsyncImage(
                model = ToolsHelper.getPigImageUrl(pig.id),
                contentDescription = pig.nama,
                placeholder = painterResource(R.drawable.img_placeholder),
                error = painterResource(R.drawable.img_placeholder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp),
                contentScale = ContentScale.Fit
            )
            Text(
                text = pig.nama,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Asal Perkembangan
        InfoCard(title = "Asal Perkembangan", content = pig.asalPerkembangan)

        // Ciri-Ciri
        InfoCard(title = "Ciri-Ciri", content = pig.ciriCiri)

        // Keunggulan
        InfoCard(title = "Keunggulan", content = pig.keunggulan)
    }
}

@Composable
fun InfoCard(title: String, content: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 24.dp),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
            )
            Text(
                text = content,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

