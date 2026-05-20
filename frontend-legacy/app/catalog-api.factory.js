(function () {
  'use strict';

  angular.module('catalogApp').factory('CatalogApi', ['$http', function ($http) {
    var base = '/api';

    return {
      getProducts: function (params) {
        return $http.get(base + '/products', { params: params });
      },
      placeOrder: function (customerId, sku, quantity) {
        return $http.post(base + '/orders', {
          customerId: customerId,
          lines: [{ sku: sku, quantity: quantity }]
        });
      }
    };
  }]);
}());
