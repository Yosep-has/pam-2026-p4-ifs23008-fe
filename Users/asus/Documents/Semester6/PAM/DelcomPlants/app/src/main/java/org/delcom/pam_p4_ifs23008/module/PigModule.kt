package org.delcom.pam_p4_ifs23008.module

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import org.delcom.pam_p4_ifs23008.network.plants.service.IPigAppContainer
import org.delcom.pam_p4_ifs23008.network.plants.service.IPigRepository
import org.delcom.pam_p4_ifs23008.network.plants.service.PigAppContainer

@Module
@InstallIn(SingletonComponent::class)
object PigModule {
    @Provides
    fun providePigContainer(): IPigAppContainer {
        return PigAppContainer()
    }

    @Provides
    fun providePigRepository(container: IPigAppContainer): IPigRepository {
        return container.pigRepository
    }
}
