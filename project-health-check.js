/**
 * 项目健康检查脚本
 * 用于快速检测项目中的常见问题
 */

const fs = require('fs');
const path = require('path');

class ProjectHealthChecker {
    constructor() {
        this.issues = [];
        this.warnings = [];
        this.passed = [];
    }

    // 检查文件是否存在
    checkFileExists(filePath, description) {
        if (fs.existsSync(filePath)) {
            this.passed.push(`✅ ${description}: ${filePath}`);
            return true;
        } else {
            this.issues.push(`❌ ${description}文件缺失: ${filePath}`);
            return false;
        }
    }

    // 检查目录是否存在
    checkDirectoryExists(dirPath, description) {
        if (fs.existsSync(dirPath) && fs.statSync(dirPath).isDirectory()) {
            this.passed.push(`✅ ${description}: ${dirPath}`);
            return true;
        } else {
            this.issues.push(`❌ ${description}目录缺失: ${dirPath}`);
            return false;
        }
    }

    // 检查JSON文件格式
    checkJsonFile(filePath, description) {
        if (!this.checkFileExists(filePath, description)) {
            return false;
        }

        try {
            const content = fs.readFileSync(filePath, 'utf8');
            JSON.parse(content);
            this.passed.push(`✅ ${description}格式正确`);
            return true;
        } catch (error) {
            this.issues.push(`❌ ${description}格式错误: ${error.message}`);
            return false;
        }
    }

    // 检查前端配置
    checkFrontendConfig() {
        console.log('\n=== 检查前端配置 ===');
        
        // 检查基本文件
        this.checkFileExists('front/package.json', '前端package.json');
        this.checkFileExists('front/vue.config.js', 'Vue CLI配置');
        this.checkFileExists('front/src/main.js', '前端入口文件');
        
        // 检查关键目录
        this.checkDirectoryExists('front/src/views', '页面目录');
        this.checkDirectoryExists('front/src/utils', '工具目录');
        this.checkDirectoryExists('front/src/router', '路由目录');
        
        // 检查关键文件
        this.checkFileExists('front/src/views/Login.vue', '登录页面');
        this.checkFileExists('front/src/utils/dataFormat.js', '数据格式工具');
        this.checkFileExists('front/src/router/index.js', '路由配置');
        
        // 检查是否存在冲突的配置文件
        if (fs.existsSync('front/vite.config.js')) {
            this.warnings.push(`⚠️ 发现vite.config.js文件，可能与vue.config.js冲突`);
        }
        
        // 检查package.json格式
        this.checkJsonFile('front/package.json', '前端package.json');
    }

    // 检查后端配置
    checkBackendConfig() {
        console.log('\n=== 检查后端配置 ===');
        
        // 检查基本文件
        this.checkFileExists('back/pom.xml', '后端Maven配置');
        this.checkFileExists('back/src/main/resources/application.yml', '应用配置');
        this.checkFileExists('back/src/main/java/com/example/DemoApplication.java', '主应用类');
        
        // 检查关键目录
        this.checkDirectoryExists('back/src/main/java/com/example/Controller', 'Controller目录');
        this.checkDirectoryExists('back/src/main/java/com/example/service', 'Service目录');
        this.checkDirectoryExists('back/src/main/java/com/example/mapper', 'Mapper目录');
        this.checkDirectoryExists('back/src/main/java/com/example/pojo', 'POJO目录');
        this.checkDirectoryExists('back/src/main/java/com/example/utils', '工具类目录');
        
        // 检查关键文件
        this.checkFileExists('back/src/main/java/com/example/Controller/UserController.java', '用户控制器');
        this.checkFileExists('back/src/main/java/com/example/utils/JWTUtils.java', 'JWT工具类');
        this.checkFileExists('back/src/main/java/com/example/utils/PasswordUtils.java', '密码工具类');
        this.checkFileExists('back/src/main/java/com/example/utils/DataFormatUtils.java', '数据格式工具类');
    }

    // 检查数据格式一致性
    checkDataFormatConsistency() {
        console.log('\n=== 检查数据格式一致性 ===');
        
        // 检查前端数据格式工具
        if (this.checkFileExists('front/src/utils/dataFormat.js', '前端数据格式工具')) {
            try {
                const content = fs.readFileSync('front/src/utils/dataFormat.js', 'utf8');
                
                // 检查关键函数是否存在
                const requiredFunctions = [
                    'validateLoginResponse',
                    'formatLoginRequest',
                    'setUserDataToStorage',
                    'getUserDataFromStorage',
                    'isTokenExpired',
                    'hasPermission'
                ];
                
                requiredFunctions.forEach(func => {
                    if (content.includes(`export function ${func}`) || content.includes(`function ${func}`)) {
                        this.passed.push(`✅ 前端工具函数存在: ${func}`);
                    } else {
                        this.issues.push(`❌ 前端工具函数缺失: ${func}`);
                    }
                });
                
            } catch (error) {
                this.issues.push(`❌ 读取前端数据格式工具失败: ${error.message}`);
            }
        }
        
        // 检查后端数据格式工具
        if (this.checkFileExists('back/src/main/java/com/example/utils/DataFormatUtils.java', '后端数据格式工具')) {
            try {
                const content = fs.readFileSync('back/src/main/java/com/example/utils/DataFormatUtils.java', 'utf8');
                
                // 检查关键方法是否存在
                const requiredMethods = [
                    'formatLoginResponse',
                    'validateLoginRequest',
                    'formatUserInfoForRedis',
                    'safeLongConvert',
                    'safeStringConvert'
                ];
                
                requiredMethods.forEach(method => {
                    if (content.includes(`public static`) && content.includes(method)) {
                        this.passed.push(`✅ 后端工具方法存在: ${method}`);
                    } else {
                        this.issues.push(`❌ 后端工具方法缺失: ${method}`);
                    }
                });
                
            } catch (error) {
                this.issues.push(`❌ 读取后端数据格式工具失败: ${error.message}`);
            }
        }
    }

    // 检查登录功能完整性
    checkLoginFunctionality() {
        console.log('\n=== 检查登录功能完整性 ===');
        
        // 检查前端登录页面
        if (this.checkFileExists('front/src/views/Login.vue', '登录页面')) {
            try {
                const content = fs.readFileSync('front/src/views/Login.vue', 'utf8');
                
                if (content.includes('validateLoginResponse') && content.includes('formatLoginRequest')) {
                    this.passed.push(`✅ 登录页面使用了数据格式工具`);
                } else {
                    this.warnings.push(`⚠️ 登录页面可能未使用数据格式工具`);
                }
                
                if (content.includes('performLogin')) {
                    this.passed.push(`✅ 登录页面有统一的登录处理函数`);
                } else {
                    this.warnings.push(`⚠️ 登录页面可能缺少统一的登录处理函数`);
                }
                
            } catch (error) {
                this.issues.push(`❌ 读取登录页面失败: ${error.message}`);
            }
        }
        
        // 检查后端用户控制器
        if (this.checkFileExists('back/src/main/java/com/example/Controller/UserController.java', '用户控制器')) {
            try {
                const content = fs.readFileSync('back/src/main/java/com/example/Controller/UserController.java', 'utf8');
                
                if (content.includes('DataFormatUtils.formatLoginResponse')) {
                    this.passed.push(`✅ 用户控制器使用了数据格式工具`);
                } else {
                    this.warnings.push(`⚠️ 用户控制器可能未使用数据格式工具`);
                }
                
                if (content.includes('PasswordUtils.validatePassword')) {
                    this.passed.push(`✅ 用户控制器使用了密码验证工具`);
                } else {
                    this.warnings.push(`⚠️ 用户控制器可能未使用密码验证工具`);
                }
                
            } catch (error) {
                this.issues.push(`❌ 读取用户控制器失败: ${error.message}`);
            }
        }
    }

    // 检查测试文件
    checkTestFiles() {
        console.log('\n=== 检查测试文件 ===');
        
        this.checkFileExists('back/src/test/java/com/example/DataFormatValidationTest.java', '数据格式验证测试');
        this.checkFileExists('back/src/main/java/com/example/UserDataValidationTest.java', '用户数据验证测试');
        this.checkFileExists('front/src/utils/dataFormat.test.js', '前端数据格式测试');
        this.checkFileExists('test-users.sql', '测试用户数据脚本');
    }

    // 运行所有检查
    runAllChecks() {
        console.log('🔍 开始项目健康检查...\n');
        
        this.checkFrontendConfig();
        this.checkBackendConfig();
        this.checkDataFormatConsistency();
        this.checkLoginFunctionality();
        this.checkTestFiles();
        
        this.printResults();
    }

    // 打印检查结果
    printResults() {
        console.log('\n' + '='.repeat(50));
        console.log('📊 项目健康检查结果');
        console.log('='.repeat(50));
        
        if (this.passed.length > 0) {
            console.log('\n✅ 通过的检查项:');
            this.passed.forEach(item => console.log(`  ${item}`));
        }
        
        if (this.warnings.length > 0) {
            console.log('\n⚠️ 警告项:');
            this.warnings.forEach(item => console.log(`  ${item}`));
        }
        
        if (this.issues.length > 0) {
            console.log('\n❌ 需要修复的问题:');
            this.issues.forEach(item => console.log(`  ${item}`));
        }
        
        console.log('\n📈 统计信息:');
        console.log(`  通过: ${this.passed.length} 项`);
        console.log(`  警告: ${this.warnings.length} 项`);
        console.log(`  错误: ${this.issues.length} 项`);
        
        if (this.issues.length === 0) {
            console.log('\n🎉 项目健康状况良好！');
        } else {
            console.log('\n🔧 请根据上述问题进行修复。');
        }
        
        console.log('\n💡 提示: 运行 "npm run serve" (前端) 和 "mvn spring-boot:run" (后端) 来启动项目');
    }
}

// 运行健康检查
const checker = new ProjectHealthChecker();
checker.runAllChecks();