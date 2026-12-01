
package com.bioverity.attendance.data.model

import com.google.gson.annotations.SerializedName

data class LeaveBalanceResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("person_id")
    val personId: String,

    @SerializedName("year")
    val year: Int,

    @SerializedName("annual_leave")
    val annualLeave: LeaveDayBalance,

    @SerializedName("casual_leave")
    val casualLeave: LeaveDayBalance,

    @SerializedName("sick_leave")
    val sickLeave: LeaveDayBalance,

    @SerializedName("short_leave")
    val shortLeave: ShortLeaveBalance,

    @SerializedName("unpaid_leave")
    val unpaidLeave: UnpaidLeaveBalance
)

data class LeaveDayBalance(
    @SerializedName("entitled_days")
    val entitledDays: Int?,

    @SerializedName("used_days")
    val usedDays: Int,

    @SerializedName("remaining_days")
    val remainingDays: Int?,

    @SerializedName("configured")
    val configured: Boolean? = null
)

data class ShortLeaveBalance(
    @SerializedName("entitled_hours")
    val entitledHours: Double?,

    @SerializedName("used_hours")
    val usedHours: Double,

    @SerializedName("remaining_hours")
    val remainingHours: Double?,

    @SerializedName("configured")
    val configured: Boolean
)

data class UnpaidLeaveBalance(
    @SerializedName("entitled_days")
    val entitledDays: Int?,

    @SerializedName("used_days")
    val usedDays: Int,

    @SerializedName("remaining_days")
    val remainingDays: Int?
)
