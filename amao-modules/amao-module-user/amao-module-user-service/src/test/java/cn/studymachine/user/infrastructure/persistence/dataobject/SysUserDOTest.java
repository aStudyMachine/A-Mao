package cn.studymachine.user.infrastructure.persistence.dataobject;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

class SysUserDOTest {

    @Test
    void toString_excludesPasswordHash() {
        String passwordHash = "test-password-hash";
        SysUserDO user = new SysUserDO().setPassword(passwordHash);

        assertFalse(user.toString().contains(passwordHash));
    }
}
