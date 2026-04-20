(ns shoptype.domain.vendors)

(def vendor-connections
  [{:id "vendor-shopify-acme"
    :operator-id "op-demo"
    :name "Acme Supply"
    :provider-type :shopify
    :status :active
    :shop-url "acme-supply.myshopify.com"}
   {:id "vendor-shopify-luma"
    :operator-id "op-demo"
    :name "Luma Atelier"
    :provider-type :shopify
    :status :active
    :shop-url "luma-atelier.myshopify.com"}])

(defn all []
  vendor-connections)

(defn for-operator [operator-id]
  (filter #(= operator-id (:operator-id %)) vendor-connections))

(defn find-by-id [vendor-id]
  (some #(when (= vendor-id (:id %)) %) vendor-connections))
