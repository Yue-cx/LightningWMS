import request from "@/utils/request";

export function getDashboardOverview() {
  return request({
    url: "/stats/dashboard/overview",
    method: "get"
  });
}

