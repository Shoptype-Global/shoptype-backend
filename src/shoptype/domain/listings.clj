(ns shoptype.domain.listings)

(def listings
  [{:id "listing-acme-crewneck"
    :operator-id "op-demo"
    :vendor-connection-id "vendor-shopify-acme"
    :title "Acme Crewneck"
    :slug "acme-crewneck"
    :description "Heavyweight sweatshirt fulfilled by Acme Supply."
    :operator-price 9900M
    :vendor-price 8200M
    :currency "USD"
    :provider-sku "ACME-SWEAT-01"
    :provider-variant-id "gid://shopify/ProductVariant/1001"
    :availability :in-stock}
   {:id "listing-luma-cap"
    :operator-id "op-demo"
    :vendor-connection-id "vendor-shopify-luma"
    :title "Luma Travel Cap"
    :slug "luma-travel-cap"
    :description "Packable cap fulfilled by Luma Atelier."
    :operator-price 4200M
    :vendor-price 3100M
    :currency "USD"
    :provider-sku "LUMA-CAP-02"
    :provider-variant-id "gid://shopify/ProductVariant/2002"
    :availability :in-stock}])

(defn all []
  listings)

(defn for-operator [operator-id]
  (filter #(= operator-id (:operator-id %)) listings))

(defn find-by-id [listing-id]
  (some #(when (= listing-id (:id %)) %) listings))
