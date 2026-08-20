package com.github.wumke.RNExitApp;

import com.facebook.react.bridge.ReactApplicationContext;
import com.facebook.react.bridge.ReactContextBaseJavaModule;
import com.facebook.react.bridge.ReactMethod;

/* loaded from: classes.dex */
public class RNExitApp extends ReactContextBaseJavaModule {
    private final RNExitAppImpl delegate;

    public RNExitApp(ReactApplicationContext reactApplicationContext) {
        super(reactApplicationContext);
        this.delegate = new RNExitAppImpl(reactApplicationContext);
    }

    @Override // com.facebook.react.bridge.NativeModule
    public String getName() {
        return RNExitAppImpl.NAME;
    }

    @ReactMethod
    public void exitApp() {
        this.delegate.exitApp();
    }
}
