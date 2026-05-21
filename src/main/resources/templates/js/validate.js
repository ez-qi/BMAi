// static/js/validate.js
/**
 * 通用表单非空校验
 * @param {string} value - 待校验的值
 * @param {string} tip - 为空时的提示语
 * @returns {boolean}
 */
function checkRequired(value, tip) {
    if (!value.trim()) {
        alert(tip);
        return false;
    }
    return true;
}

/**
 * 邮箱格式校验
 * @param {string} email - 邮箱地址
 * @returns {boolean}
 */
function checkEmail(email) {
    const emailReg = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailReg.test(email.trim())) {
        alert("请输入正确的邮箱格式");
        return false;
    }
    return true;
}

/**
 * 两次密码一致性校验
 * @param {string} pwd1 - 密码1
 * @param {string} pwd2 - 密码2
 * @returns {boolean}
 */
function checkPwdSame(pwd1, pwd2) {
    if (pwd1.trim() !== pwd2.trim()) {
        alert("两次输入的密码不一致！");
        return false;
    }
    return true;
}

/**
 * 登录表单校验
 * @returns {boolean}
 */
function checkLogin() {
    const username = document.getElementById("username").value;
    const password = document.getElementById("password").value;
    return checkRequired(username, "请输入用户名")
        && checkRequired(password, "请输入密码");
}

/**
 * 注册表单校验
 * @returns {boolean}
 */
function checkRegister() {
    const username = document.getElementById("username").value;
    const pwd = document.getElementById("password").value;
    const repwd = document.getElementById("repassword").value;
    const email = document.getElementById("email").value;

    return checkRequired(username, "请输入用户名")
        && checkRequired(pwd, "请输入密码")
        && checkRequired(repwd, "请再次输入密码")
        && checkPwdSame(pwd, repwd)
        && checkRequired(email, "请输入邮箱")
        && checkEmail(email);
}