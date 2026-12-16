package com.mypoly.sharedofficebooking.network;

import com.mypoly.sharedofficebooking.data.OperationResult;

public interface DataCallback<T> {
    void onComplete(OperationResult<T> result);
}