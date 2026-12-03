package org.ucb.dentatrack.di

import org.ucb.dentatrack.Odontogram.Domain.UseCase.SyncOdontogramUseCase
import org.ucb.dentatrack.Logs.Domain.UseCase.SendLogsUseCase
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import org.ucb.dentatrack.Appointments.Domain.UseCase.ChangeAppointmentStatusUseCase
import org.ucb.dentatrack.Appointments.Domain.UseCase.GetAppointmentsUseCase
import org.ucb.dentatrack.Appointments.Domain.UseCase.SaveAppointmentUseCase
import org.ucb.dentatrack.ArtificialIntelligence.Domain.UseCase.ExplainTreatmentPlanUseCase
import org.ucb.dentatrack.Care.Domain.UseCase.GetDailyCareUseCase
import org.ucb.dentatrack.Care.Domain.UseCase.SaveCareItemUseCase
import org.ucb.dentatrack.Care.Domain.UseCase.SetCareCompletedUseCase
import org.ucb.dentatrack.Configuration.Domain.UseCase.ObserveRemoteConfigUseCase
import org.ucb.dentatrack.Login.Domain.UseCase.LoginUseCase
import org.ucb.dentatrack.Login.Domain.UseCase.LogoutUseCase
import org.ucb.dentatrack.Notifications.Domain.UseCase.RefreshDeviceTokenUseCase
import org.ucb.dentatrack.Notifications.Domain.UseCase.RegisterDeviceTokenUseCase
import org.ucb.dentatrack.Notifications.Domain.UseCase.UnregisterDeviceTokenUseCase
import org.ucb.dentatrack.Odontogram.Domain.UseCase.GetOdontogramUseCase
import org.ucb.dentatrack.Odontogram.Domain.UseCase.RestoreOdontogramUseCase
import org.ucb.dentatrack.Register.Domain.UseCase.RegisterUseCase
import org.ucb.dentatrack.Login.Domain.UseCase.GetCurrentUserUseCase
import org.ucb.dentatrack.Odontogram.Domain.UseCase.SaveToothUseCase
import org.ucb.dentatrack.TreatmentPlan.Domain.UseCase.GetTreatmentPlanUseCase
import org.ucb.dentatrack.TreatmentPlan.Domain.UseCase.SaveTreatmentStepUseCase

val domainModule = module {

    singleOf(::LoginUseCase)
    singleOf(::RegisterUseCase)
    singleOf(::GetOdontogramUseCase)
    singleOf(::ObserveRemoteConfigUseCase)
    singleOf(::RegisterDeviceTokenUseCase)
    singleOf(::UnregisterDeviceTokenUseCase)
    singleOf(::LogoutUseCase)
    singleOf(::RefreshDeviceTokenUseCase)
    singleOf(::SendLogsUseCase)
    singleOf(::SyncOdontogramUseCase)
    singleOf(::RestoreOdontogramUseCase)
    singleOf(::GetCurrentUserUseCase)
    singleOf(::SaveToothUseCase)
    singleOf(::GetTreatmentPlanUseCase)
    singleOf(::SaveTreatmentStepUseCase)
    singleOf(::GetAppointmentsUseCase)
    singleOf(::SaveAppointmentUseCase)
    singleOf(::ChangeAppointmentStatusUseCase)
    singleOf(::GetDailyCareUseCase)
    singleOf(::SaveCareItemUseCase)
    singleOf(::SetCareCompletedUseCase)
    singleOf(::ExplainTreatmentPlanUseCase)
}