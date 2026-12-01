package com.bioverity.attendance.data.model

import com.google.gson.annotations.SerializedName

data class LeaveApplicationRequest(

    @SerializedName("person_id")
    val personId: String,

    @SerializedName("leave_date")
    val leaveDate: String,

    @SerializedName("reason")
    val reason: String,

    @SerializedName("attachment_url")
    val attachmentUrl: String?,

    @SerializedName("end_date")
    val endDate: String? = null,

    @SerializedName("leave_type")
    val leaveType: String? = null,

    @SerializedName("total_hours")
    val totalHours: Double? = null
)