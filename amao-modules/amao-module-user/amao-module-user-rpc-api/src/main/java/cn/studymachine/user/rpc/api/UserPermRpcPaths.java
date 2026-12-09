package cn.studymachine.user.rpc.api;

/**
 * 用户权限 RPC 的路由。服务端和客户端共用相对路径，完整地址还包含项目统一的 API 前缀。
 */
public final class UserPermRpcPaths {

    /** 用户域 RPC 的入口路径。 */
    public static final String BASE_PATH = "/rpc/user";

    /** 按用户主键查询角色和权限的操作路径。 */
    public static final String GET_USER_PERM = "/getUserPerm";

    private UserPermRpcPaths() {
    }
}
