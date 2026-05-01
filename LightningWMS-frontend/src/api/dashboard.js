import request from "@/utils/request";

export function getDashboardOverview() {
  return request({
    url: "/stats/dashboard/overview",
    method: "get"
  });
}

export function getDashboardTodo() {
  return request({
    url: "/stats/dashboard/todo",
    method: "get"
  });
}

export function getDashboardRecentLogs() {
  return request({
    url: "/stats/dashboard/recent-logs",
    method: "get"
  });
}

export function getAnalysisOverview() {
  return request({
    url: "/stats/analysis/overview",
    method: "get"
  });
}

export function generateAiAnalysisReport() {
  return request({
    url: "/ai/analysis/report",
    method: "post",
    timeout: 120000
  });
}
