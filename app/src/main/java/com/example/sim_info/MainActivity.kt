package com.example.sim_info

import android.content.Context
import android.os.Bundle
import android.telephony.TelephonyManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sim_info.ui.theme.SIM_InfoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SIM_InfoTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    SimInfoScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

// Simple data structure to hold the permission-free SIM data properties
data class SimData(
    val simState: String,
    val carrierName: String,
    val simCountryIso: String,
    val simOperatorCode: String,
    val currentNetworkCountryIso: String,
    val networkOperatorName: String,
    val registeredOperatorCode: String,
    val phoneType: String,
    val roamingStatus: String,
    val dataState: String
)

@Composable
fun SimInfoScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    // Remember the fetched SIM metrics so they don't re-query on every recomposition
    val simData = remember { fetchPermissionFreeSimData(context) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Permission-Free SIM Info",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Displaying each completely permission-free property
        InfoRowCard(label = "SIM Hardware State", value = simData.simState)
        InfoRowCard(label = "Carrier / SIM Name", value = simData.carrierName)
        InfoRowCard(label = "SIM ISO Country Code", value = simData.simCountryIso)
        InfoRowCard(label = "SIM Operator Code (MCC+MNC)", value = simData.simOperatorCode)
        InfoRowCard(label = "Connected Network Carrier", value = simData.networkOperatorName)
        InfoRowCard(label = "Network Operator Code (MCC+MNC)", value = simData.registeredOperatorCode)
        InfoRowCard(label = "Connected Network Country", value = simData.currentNetworkCountryIso)
        InfoRowCard(label = "Phone Type", value = simData.phoneType)
        InfoRowCard(label = "Roaming Status", value = simData.roamingStatus)
        InfoRowCard(label = "Data State", value = simData.dataState)
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
fun InfoRowCard(label: String, value: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }
    }
}

fun fetchPermissionFreeSimData(context: Context): SimData {
    val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager

    val stateString = when (tm.simState) {
        TelephonyManager.SIM_STATE_READY -> "Ready / Active"
        TelephonyManager.SIM_STATE_ABSENT -> "No SIM Card Present"
        TelephonyManager.SIM_STATE_NETWORK_LOCKED -> "Network Locked"
        TelephonyManager.SIM_STATE_PIN_REQUIRED -> "PIN Locked"
        TelephonyManager.SIM_STATE_PUK_REQUIRED -> "PUK Locked"
        else -> "Unknown / Initializing"
    }


    val phoneTypeString = when (tm.phoneType) {
        TelephonyManager.PHONE_TYPE_GSM -> "GSM"
        TelephonyManager.PHONE_TYPE_CDMA -> "CDMA"
        TelephonyManager.PHONE_TYPE_SIP -> "SIP"
        TelephonyManager.PHONE_TYPE_NONE -> "None"
        else -> "Unknown"
    }
    val dataStateString = when (tm.dataState) {
        TelephonyManager.DATA_CONNECTED -> "Connected"
        TelephonyManager.DATA_CONNECTING -> "Connecting"
        TelephonyManager.DATA_DISCONNECTED -> "Disconnected"
        TelephonyManager.DATA_SUSPENDED -> "Suspended"
        else -> "Unknown"
    }

    return SimData(
        simState = stateString,
        carrierName = tm.simOperatorName.ifBlank { "Unavailable" },
        simCountryIso = tm.simCountryIso.ifBlank { "Unavailable" }.uppercase(),
        simOperatorCode = tm.simOperator.ifBlank { "Unavailable" },
        currentNetworkCountryIso = tm.networkCountryIso.ifBlank { "Unavailable" }.uppercase(),
        networkOperatorName = tm.networkOperatorName.ifBlank { "Unavailable" },
        registeredOperatorCode = tm.networkOperator.ifBlank { "Unavailable" },
        phoneType = phoneTypeString,
        roamingStatus = if (tm.isNetworkRoaming) "Roaming" else "Not Roaming",
        dataState = dataStateString
    )
}

@Preview(showBackground = true)
@Composable
fun SimInfoScreenPreview() {
    SIM_InfoTheme {
        SimInfoScreen()
    }
}