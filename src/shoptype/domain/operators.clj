(ns shoptype.domain.operators)

(def operators
  [{:id "op-demo"
    :name "Shoptype House"
    :slug "shoptype-house"
    :merchant-of-record :operator
    :payment-provider :stripe
    :vendor-connection-ids ["vendor-shopify-acme" "vendor-shopify-luma"]}])

(defn all []
  operators)

(defn find-by-id [operator-id]
  (some #(when (= (:id %) operator-id) %) operators))
