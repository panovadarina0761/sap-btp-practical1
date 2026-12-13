sap.ui.define([
    "sap/ui/core/mvc/Controller",
    "sap/ui/model/Filter",
    "sap/ui/model/FilterOperator",
    "sap/m/MessageBox"
], function (Controller, Filter, FilterOperator, MessageBox) {
    "use strict";

    return Controller.extend("ua.kpi.suppliers.controller.App", {
        _getText: function (sKey, aArgs) {
            return this.getOwnerComponent().getModel("i18n").getResourceBundle().getText(sKey, aArgs);
        },

        onUpdateFinished: function (oEvent) {
            var iTotal = oEvent.getParameter("total");
            this.byId("tableTitle").setText(this._getText("suppliersCount", [iTotal]));
        },

        onSearch: function (oEvent) {
            var sQuery = oEvent.getParameter("query");
            var aFilters = sQuery ? [new Filter("CompanyName", FilterOperator.Contains, sQuery)] : [];
            this.byId("suppliersTable").getBinding("items").filter(aFilters);
        },

        onPress: function (oEvent) {
            var oSupplier = oEvent.getSource().getBindingContext().getObject();
            var sDetails = [
                this._getText("colContact") + ": " + oSupplier.ContactName + " (" + oSupplier.ContactTitle + ")",
                this._getText("address") + ": " + oSupplier.Address + ", " + oSupplier.City + ", " + oSupplier.Country,
                this._getText("colPhone") + ": " + oSupplier.Phone
            ].join("\n");
            MessageBox.information(sDetails, { title: oSupplier.CompanyName });
        }
    });
});
