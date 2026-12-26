(defproject adsb-pipeline "0.1.0-SNAPSHOT"
  :description "FIXME: write description"
  :url "https://example.com/FIXME"
  :license {:name "EPL-2.0 OR GPL-2.0-or-later WITH Classpath-exception-2.0"
            :url "https://www.eclipse.org/legal/epl-2.0/"}
  :dependencies [[org.clojure/clojure "1.12.8"]
                 [com.taoensso/telemere "1.4.0"] ; https://github.com/taoensso/telemere
                 ]
  :plugins [[dev.weavejester/lein-cljfmt "0.16.6"] ; https://github.com/weavejester/cljfmt
            ]
  :main ^:skip-aot adsb-pipeline.core
  :target-path "target/%s"
  :profiles {:uberjar {:aot :all
                       :jvm-opts ["-Dclojure.compiler.direct-linking=true"]}})
