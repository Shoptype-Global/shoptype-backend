(ns shoptype.main
  (:gen-class)
  (:require [ring.adapter.jetty :refer [run-jetty]]
            [shoptype.api :refer [app]]))

(defn -main [& _args]
  (run-jetty app {:port 4000 :join? false}))
