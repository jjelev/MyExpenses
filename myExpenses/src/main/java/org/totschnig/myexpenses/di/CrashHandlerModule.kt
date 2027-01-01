package org.totschnig.myexpenses.di

import dagger.Module
import dagger.Provides
import javax.inject.Singleton
import org.totschnig.myexpenses.preference.PrefHandler
import org.totschnig.myexpenses.util.crashreporting.CrashHandler

@Module
open class CrashHandlerModule {
    @Provides
    @Singleton
    open fun providesCrashHandler(
        prefHandler: PrefHandler
    ): CrashHandler = CrashHandler.NO_OP // personal fork: no crash reports to upstream
}
