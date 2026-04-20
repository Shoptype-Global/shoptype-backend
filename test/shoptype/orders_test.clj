(ns shoptype.orders-test
  (:require [clojure.test :refer [deftest is testing]]
            [shoptype.domain.orders :as orders]))

(deftest split-dispatch-orders-groups-items-by-vendor
  (testing "cart items are grouped into one dispatch order per vendor"
    (let [dispatch-orders (orders/split-dispatch-orders
                           [{:listing-id "listing-acme-crewneck" :quantity 1}
                            {:listing-id "listing-luma-cap" :quantity 2}])]
      (is (= 2 (count dispatch-orders)))
      (is (= #{"vendor-shopify-acme" "vendor-shopify-luma"}
             (set (map :vendor-connection-id dispatch-orders)))))))

(deftest build-order-computes-order-total
  (testing "order totals are derived from operator prices"
    (let [order (orders/build-order
                 {:operator-id "op-demo"
                  :buyer {:email "buyer@example.com"}
                  :cart-items [{:listing-id "listing-acme-crewneck" :quantity 1}
                               {:listing-id "listing-luma-cap" :quantity 2}]})]
      (is (= 18300M (:total order)))
      (is (= :paid (:status order))))))

(deftest demo-order-is-available-for-local-dev
  (testing "the local dev flow has a deterministic demo order payload"
    (let [order (orders/demo-order)]
      (is (= "order-demo-1001" (:id order)))
      (is (= 2 (count (:dispatch-orders order)))))))
