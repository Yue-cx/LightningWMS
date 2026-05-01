import { getCurrentUser, logout as logoutRequest } from "@/api/auth";
import { removeToken } from "@/utils/auth";

const defaultUserInfo = () => ({
  id: null,
  username: "",
  realName: "演示用户",
  avatar: "",
  roles: [],
  permissions: [],
  menus: null
});

const state = {
  token: "",
  userInfo: defaultUserInfo()
};

const mutations = {
  SET_TOKEN(state, token) {
    state.token = token;
  },
  SET_USER_INFO(state, userInfo) {
    state.userInfo = {
      ...defaultUserInfo(),
      ...(userInfo || {})
    };
  },
  RESET_USER_STATE(state) {
    state.token = "";
    state.userInfo = defaultUserInfo();
  }
};

const actions = {
  async fetchCurrentUser({ commit }) {
    const response = await getCurrentUser();
    commit("SET_USER_INFO", response.data || {});
  },
  async logout({ commit }) {
    try {
      await logoutRequest();
    } catch (error) {
      // Ignore server-side logout errors and clear local state.
    }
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
