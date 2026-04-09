package com.staninna.flowerfriends.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.staninna.flowerfriends.FlowerFriendsApplication
import com.staninna.flowerfriends.data.repository.FriendRepository
import com.staninna.flowerfriends.ui.garden.GardenScreen
import com.staninna.flowerfriends.ui.garden.GardenViewModel

@Composable
fun FlowerFriendsApp() {
    val context = LocalContext.current
    val app = context.applicationContext as FlowerFriendsApplication
    val gardenViewModel: GardenViewModel = viewModel(
        factory = GardenViewModel.factory(
            repository = FriendRepository(app.database),
        ),
    )
    val friends by gardenViewModel.friends.collectAsState()
    GardenScreen(
        friends = friends,
        onWaterThisWeek = gardenViewModel::waterThisWeek,
        onAddFriend = gardenViewModel::addFriend,
        onUpdateFriend = gardenViewModel::updateFriend,
        onDeleteFriend = gardenViewModel::deleteFriend,
        onSavePlan = gardenViewModel::savePlan,
        onClearPlan = gardenViewModel::clearPlan,
        onCompleteFertilize = gardenViewModel::completeFertilize,
        todayKey = gardenViewModel.todayKey(),
        waterPoints = gardenViewModel.waterPoints(),
    )
}
