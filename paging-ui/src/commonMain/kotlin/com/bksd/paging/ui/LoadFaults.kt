package com.bksd.paging.ui

import androidx.paging.LoadState
import com.bksd.foundation.Fault
import com.bksd.foundation.FaultException

internal fun LoadState.faultOrNull(): Fault? = ((this as? LoadState.Error)?.error as? FaultException)?.fault
