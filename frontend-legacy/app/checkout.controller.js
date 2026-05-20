(function () {
  'use strict';

  angular.module('catalogApp').controller('CheckoutController', ['$scope', 'CatalogApi', function ($scope, CatalogApi) {
    $scope.form = { sku: '', quantity: 1 };
    $scope.order = null;
    $scope.error = '';

    $scope.submit = function () {
      $scope.error = '';
      $scope.order = null;
      CatalogApi.placeOrder(1, $scope.form.sku, $scope.form.quantity).then(function (response) {
        $scope.order = response.data;
      }, function (response) {
        $scope.error = (response.data && response.data.detail) || 'The order could not be placed.';
      });
    };
  }]);
}());
