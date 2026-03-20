import { removeToken } from "@/utils/auth";

const state = {
  token: "",
  userInfo: {
    realName: "演示用户",
    roles: ["ADMIN"]
  }
};

const mutations = {
  SET_TOKEN(state, token) {
    state.token = token;
  },
  SET_USER_INFO(state, userInfo) {
    state.userInfo = userInfo;
  },
  RESET_USER_STATE(state) {
    state.token = "";
    state.userInfo = {
      realName: "演示用户",
      roles: ["ADMIN"]
    };
  }
};

const actions = {
  logout({ commit }) {
    removeToken();
    commit("RESET_USER_STATE");
  }
};

export default {
  namespaced: true,
  state,
  mutations,
  actions
};

