package com.zpi.musicassistant.viewmodels

import androidx.lifecycle.ViewModel
import com.zpi.musicassistant.datastore.TriggerCacheManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class TriggerViewModel @Inject constructor(
    private val triggerCacheManager: TriggerCacheManager
): ViewModel(){
    // TODO Implement CRUD operations and messaging with wear os
}