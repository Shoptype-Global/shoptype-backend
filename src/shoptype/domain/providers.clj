(ns shoptype.domain.providers)

(defprotocol CatalogProvider
  (import-catalog [this vendor-connection]))

(defprotocol OrderDispatchProvider
  (dispatch-order [this vendor-connection dispatch-order]))

(defprotocol OrderStatusProvider
  (sync-status [this vendor-connection dispatch-order]))

(defrecord ShopifyProvider []
  CatalogProvider
  (import-catalog [_ vendor-connection]
    {:provider :shopify
     :vendor-connection-id (:id vendor-connection)
     :products [{:provider-product-id "gid://shopify/Product/100"
                 :provider-variant-id "gid://shopify/ProductVariant/1001"
                 :title "Acme Crewneck"
                 :price 8200M
                 :currency "USD"}]})

  OrderDispatchProvider
  (dispatch-order [_ vendor-connection dispatch-order]
    {:provider :shopify
     :vendor-connection-id (:id vendor-connection)
     :dispatch-order-id (:id dispatch-order)
     :provider-order-id (str "shopify-order-" (:id dispatch-order))
     :status :accepted})

  OrderStatusProvider
  (sync-status [_ vendor-connection dispatch-order]
    {:provider :shopify
     :vendor-connection-id (:id vendor-connection)
     :dispatch-order-id (:id dispatch-order)
     :status :in-transit
     :tracking-number (str "TRACK-" (:id dispatch-order))}))

(defn provider-for [provider-type]
  (case provider-type
    :shopify (->ShopifyProvider)
    nil))
