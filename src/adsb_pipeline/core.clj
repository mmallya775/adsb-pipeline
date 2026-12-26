(ns adsb-pipeline.core
  (:gen-class)
  (:require
   [clojure.java.io :as io]
   [taoensso.telemere :as t])
  (:import
   [java.io IOException]
   [java.net InetSocketAddress Socket]))

(defonce ^:private client (atom nil))
(defonce ^:private socket (atom nil))

(defn- connect
  [hostname port]
  (try
    (let [socket-address (InetSocketAddress. hostname port)
          s (doto (Socket.)
              (.setKeepAlive true)
              (.setSoTimeout 60000)
              (.connect socket-address 5000))]
      (t/log! :info (str "Connected with hostname: " hostname " port: " port))
      (reset! socket s))
    (catch IOException e
      (t/log! :warn (str "Connection failed: " (ex-message e)))
      (when @socket
        (.close @socket))
      nil)))

(defn- stop!
  []
  (when (and @client
             (not (future-done? @client)))
    (t/log! :info "Stopping now!"))
  (some-> @client future-cancel)
  (some-> @socket .close))

(defn- handle-lines
  [line]
  (println line))

(defn- start!
  [{:keys [hostname port reconnect-ms] :as _opts}]
  (stop!)
  (reset! client
          (future
            (loop []
              (when-let [connection (connect hostname port)]
                (try
                  (with-open [rdr (io/reader connection)]
                    (run! handle-lines (line-seq rdr)) ; blocks until EOF or error
                    (t/log! :warn "Connection closed"))
                  (catch IOException e
                    (t/log! :warn (str "Connection lost: " (ex-message e))))))
              (when-not (future-cancelled? @client)
                (t/log! :info (str "Re-connecting in: " (quot reconnect-ms 1000) " s"))
                (Thread/sleep reconnect-ms)
                (recur))))))

(defn -main
  "I don't do a whole lot ... yet."
  [& args]
  (println "Hello, World!"))


;;;;;;;;;; REPL Tests ;;;;;;;;;;;;;;;;;;;;;;;;;;
(comment

  (start! {:hostname "192.168.2.214"
           :port 30003
           :reconnect-ms 5000})

  (stop!)

  
  ;;
  )
