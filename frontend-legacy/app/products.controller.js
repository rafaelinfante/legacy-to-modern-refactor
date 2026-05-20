(function () {
  'use strict';

  angular.module('catalogApp').controller('ProductsController', ['$scope', 'CatalogApi', function ($scope, CatalogApi) {
    $scope.products = [];
    $scope.query = '';
    $scope.page = 0;
    $scope.size = 5;
    $scope.totalPages = 0;
    $scope.message = '';

    function load() {
      var params = { page: $scope.page, size: $scope.size };
      if ($scope.query) {
        params.q = $scope.query;
      }
      CatalogApi.getProducts(params).then(function (response) {
        $scope.products = response.data.content;
        $scope.totalPages = response.data.totalPages;
      }, function () {
        $scope.message = 'Could not reach the API on :8080.';
      });
    }

    $scope.search = function () {
      $scope.page = 0;
      load();
    };

    $scope.nextPage = function () {
      if ($scope.page + 1 < $scope.totalPages) {
        $scope.page += 1;
        load();
      }
    };

    $scope.prevPage = function () {
      if ($scope.page > 0) {
        $scope.page -= 1;
        load();
      }
    };

    $scope.buy = function (product) {
      CatalogApi.placeOrder(1, product.sku, 1).then(function (response) {
        var order = response.data;
        $scope.message = 'Order #' + order.id + ' placed — total ' + (order.totalCents / 100).toFixed(2);
        load();
      }, function () {
        $scope.message = 'Could not place an order for ' + product.sku + '.';
      });
    };

    load();
  }]);
}());
