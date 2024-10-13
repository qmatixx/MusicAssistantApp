package com.zpi.musicassistant
//
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.ViewModelProvider
//import com.zpi.musicassistant.backend.api.AccountsAPI
//import com.zpi.musicassistant.backend.api.SongsAPI
//import com.zpi.musicassistant.spotify.api.SpotifyAPI
//
//class MainViewModelFactory(
//    private val spotifyAPI: SpotifyAPI,
//    private val songsAPI: SongsAPI,
//    private val accountsAPI: AccountsAPI
//) : ViewModelProvider.Factory {
//
//    override fun <T : ViewModel> create(modelClass: Class<T>): T {
//        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
//            @Suppress("UNCHECKED_CAST")
//            return MainViewModel(spotifyAPI, songsAPI, accountsAPI) as T
//        }
//        throw IllegalArgumentException("Unknown ViewModel class")
//    }
//}