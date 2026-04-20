(ns shoptype.domain.orders
  (:require [shoptype.domain.listings :as listings]))

(def demo-checkout-payload
  {:operator-id "op-demo"
   :buyer {:email "buyer@example.com"}
   :cart-items [{:listing-id "listing-acme-crewneck" :quantity 1}
                {:listing-id "listing-luma-cap" :quantity 2}]})

(defn split-dispatch-orders [cart-items]
  (->> cart-items
       (map (fn [{:keys [listing-id quantity]}]
              (let [listing (listings/find-by-id listing-id)]
                {:listing-id listing-id
                 :quantity quantity
                 :vendor-connection-id (:vendor-connection-id listing)
                 :title (:title listing)
                 :unit-price (:operator-price listing)})))
       (group-by :vendor-connection-id)
       (map-indexed
        (fn [idx [vendor-connection-id items]]
          {:id (str "dispatch-" (inc idx))
           :vendor-connection-id vendor-connection-id
           :status :pending
           :items (vec items)}))
       vec))

(defn build-order [{:keys [operator-id buyer cart-items]}]
  (let [dispatch-orders (split-dispatch-orders cart-items)
        total (reduce + (map (fn [{:keys [quantity unit-price]}]
                               (* quantity unit-price))
                             (mapcat :items dispatch-orders)))]
    {:id "order-demo-1001"
     :operator-id operator-id
     :buyer buyer
     :status :paid
     :currency "USD"
     :total total
     :dispatch-orders dispatch-orders}))

(defn demo-order []
  (build-order demo-checkout-payload))
