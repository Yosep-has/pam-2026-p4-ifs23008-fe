package org.delcom.pam_p4_ifs23008

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint
import org.delcom.pam_p4_ifs23008.ui.UIApp
import org.delcom.pam_p4_ifs23008.ui.theme.DelcomTheme
import org.delcom.pam_p4_ifs23008.ui.viewmodels.PigViewModel
import org.delcom.pam_p4_ifs23008.ui.viewmodels.PlantViewModel

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val plantViewModel: PlantViewModel by viewModels()
    private val pigViewModel: PigViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DelcomTheme {
                UIApp(
                    plantViewModel = plantViewModel,
                    pigViewModel = pigViewModel
                )
            }
        }
    }
}