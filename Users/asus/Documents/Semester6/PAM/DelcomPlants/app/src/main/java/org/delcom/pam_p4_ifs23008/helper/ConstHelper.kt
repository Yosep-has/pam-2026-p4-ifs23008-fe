package org.delcom.pam_p4_ifs23008.helper

class ConstHelper {
    // Route Names
    enum class RouteNames(val path: String) {
        Home(path = "home"),
        Profile(path = "profile"),
        Plants(path = "plants"),
        PlantsAdd(path = "plants/add"),
        PlantsDetail(path = "plants/{plantId}"),
        PlantsEdit(path = "plants/{plantId}/edit"),

        Pigs(path = "pigs"),
        PigsAdd(path = "pigs/add"),
        PigsDetail(path = "pigs/{pigId}"),
        PigsEdit(path = "pigs/{pigId}/edit"),
    }
}
