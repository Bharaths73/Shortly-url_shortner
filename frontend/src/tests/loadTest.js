import http from "k6/http";
import { check } from "k6";

export const options = {
    scenarios: {
        redirects: {
            executor: "ramping-arrival-rate",
            startRate: 50,
            timeUnit: "1s",
            preAllocatedVUs: 200,
            maxVUs: 2000,

            stages: [
                { target: 100, duration: "2m" },
                { target: 300, duration: "5m" },
                { target: 500, duration: "5m" },
                { target: 1000, duration: "10m" },
                { target: 100, duration: "2m" },
                { target: 0, duration: "1m" }
            ]
        }
    },

    thresholds: {
        http_req_duration: ["p(95)<100", "p(99)<250"],
        http_req_failed: ["rate<0.001"],
        checks: ["rate>0.999"],
        dropped_iterations: ["count==0"]
    }
};

export default function () {
    const response = http.get(
        `${import.meta.env.VITE_API_BASE_URL}/${import.meta.env.VITE_SHORT_CODE}`,
        {
            redirects: 0,
            timeout: "5s"
        }
    );

    check(response, {
        "status is 302": (r) => r.status === 302,
        "location header exists": (r) =>
            Boolean(r.headers.Location)
    });
}