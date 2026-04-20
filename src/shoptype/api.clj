(ns shoptype.api
  (:require [compojure.core :refer [GET POST OPTIONS defroutes]]
            [compojure.route :as route]
            [ring.middleware.json :refer [wrap-json-body wrap-json-response]]
            [shoptype.domain.jobs :as jobs]
            [shoptype.domain.listings :as listings]
            [shoptype.domain.operators :as operators]
            [shoptype.domain.orders :as orders]
            [shoptype.domain.providers :as providers]
            [shoptype.domain.vendors :as vendors]))

(defn json-response [body]
  {:status 200
   :body body})

(defn checkout-response [payload]
  (let [order (orders/build-order payload)]
    (json-response
     {:order order
      :jobs (mapv jobs/build-dispatch-job (:dispatch-orders order))})))

(defn enrich-dispatch-order [dispatch-order]
  (let [vendor-connection (vendors/find-by-id (:vendor-connection-id dispatch-order))
        provider (providers/provider-for (:provider-type vendor-connection))
        dispatch (providers/dispatch-order provider vendor-connection dispatch-order)
        status (providers/sync-status provider vendor-connection dispatch-order)]
    (assoc dispatch-order
           :vendor-name (:name vendor-connection)
           :dispatch-preview dispatch
           :fulfillment status)))

(defn dispatch-preview [dispatch-order]
  (let [vendor-connection (vendors/find-by-id (:vendor-connection-id dispatch-order))
        provider (providers/provider-for (:provider-type vendor-connection))]
    (providers/dispatch-order provider vendor-connection dispatch-order)))

(defn demo-order-response []
  (let [order (orders/demo-order)
        enriched-dispatch-orders (mapv enrich-dispatch-order (:dispatch-orders order))]
    (json-response
     {:order (assoc order :dispatch-orders enriched-dispatch-orders)
      :jobs (mapv jobs/build-dispatch-job enriched-dispatch-orders)})))

(defn wrap-dev-cors [handler]
  (fn [request]
    (let [response (handler request)]
      (if response
        (update response :headers merge
                {"Access-Control-Allow-Origin" "*"
                 "Access-Control-Allow-Headers" "Content-Type"
                 "Access-Control-Allow-Methods" "GET,POST,OPTIONS"})
        response))))

(defroutes routes
  (GET "/health" []
    (json-response {:ok true :service "shoptype-backend"}))

  (GET "/api/orders/demo" []
    (demo-order-response))

  (GET "/api/operators" []
    (json-response {:operators (operators/all)}))

  (GET "/api/vendors" []
    (json-response {:vendors (vendors/all)}))

  (GET "/api/listings" []
    (json-response {:listings (listings/all)}))

  (POST "/api/checkout" request
    (checkout-response (:body request)))

  (POST "/api/dispatch/preview" request
    (let [dispatch-order (-> request :body :dispatch-order)]
      (json-response {:dispatch (dispatch-preview dispatch-order)})))

  (OPTIONS "*" []
    {:status 204
     :headers {"Access-Control-Allow-Origin" "*"
               "Access-Control-Allow-Headers" "Content-Type"
               "Access-Control-Allow-Methods" "GET,POST,OPTIONS"}
     :body ""})

  (route/not-found
   {:status 404
    :body {:error "Not found"}}))

(def app
  (-> routes
      (wrap-json-body {:keywords? true})
      wrap-json-response
      wrap-dev-cors))
