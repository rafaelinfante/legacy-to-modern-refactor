(function () {
  'use strict';

  angular
    .module('catalogApp', ['ngRoute'])
    .config(['$routeProvider', '$locationProvider', function ($routeProvider, $locationProvider) {
      $routeProvider
        .when('/products', {
          templateUrl: 'views/products.html',
          controller: 'ProductsController'
        })
        .when('/checkout', {
          templateUrl: 'views/checkout.html',
          controller: 'CheckoutController'
        })
        .otherwise({ redirectTo: '/products' });

      // Classic hashbang URLs (#!/products); no HTML5 history API.
      $locationProvider.hashPrefix('!');
    }])
    .run(['$rootScope', function ($rootScope) {
      $rootScope.appName = 'Catalog (legacy)';
    }]);
}());
