(defproject shoptype-backend "0.1.0-SNAPSHOT"
  :description "Shoptype Clojure backend"
  :url "https://example.com/shoptype"
  :license {:name "MIT"}
  :dependencies [[org.clojure/clojure "1.12.0"]
                 [ring/ring-core "1.12.2"]
                 [ring/ring-jetty-adapter "1.12.2"]
                 [ring/ring-json "0.5.1"]
                 [compojure "1.7.1"]]
  :main shoptype.main
  :profiles {:dev {:dependencies [[ring/ring-mock "0.4.0"]]}})
