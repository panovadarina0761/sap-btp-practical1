sap.ui.define([
    "sap/ui/core/mvc/Controller",
    "sap/m/MessageToast"
], function (Controller, MessageToast) {
    "use strict";

    return Controller.extend("ua.kpi.helloworld.controller.App", {
        onSayHello: function () {
            var sName = this.byId("nameInput").getValue().trim() || "World";
            var oBundle = this.getOwnerComponent().getModel("i18n").getResourceBundle();
            MessageToast.show(oBundle.getText("helloMessage", [sName]));
        }
    });
});
