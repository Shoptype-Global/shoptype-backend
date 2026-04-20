(ns shoptype.domain.jobs)

(defn build-dispatch-job [dispatch-order]
  {:job-id (str "job-" (:id dispatch-order))
   :kind :dispatch-order
   :dispatch-order-id (:id dispatch-order)
   :status :queued
   :attempt 0
   :idempotency-key (str "dispatch:" (:id dispatch-order))})
