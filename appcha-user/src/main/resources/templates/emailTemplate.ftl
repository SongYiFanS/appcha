<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta http-equiv="X-UA-Compatible" content="IE=edge">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Document</title>
    <style>
        *{
            margin: 0;
            padding: 0;
        }
        .email_warp{
            display: flex;
            justify-content: center;
            width: 100%;
            height: 100vh;
            color: #212121;
            margin-top: 100px;
            font-size: 14px;
        }
        .content{
            width: 900px;
        }
        
        .title{
            color: #1D2129;
            margin-bottom: 20px;
        }
        .desc{
            margin-bottom: 20px;
        }
        .remind{
            margin-bottom: 5px;
        }
        .click_prompt{
            color: #FF0029;
        }
        .url_link{
            line-height: 25px;
            word-break:break-all;
            margin-bottom: 5px;
        }
        .url_link a{
            text-decoration: none;
            color: #0066FF;
        }
        .remark{
            margin-bottom: 40px;
        }
        .activation_prompt{
            line-height: 25px;
            color: #c5c4c4;
        }
        .signature{
            margin-top: 20px;
            text-align: right;
            line-height: 25px;
        }
    </style>
</head>
<body>
    <div class="email_warp">
        <div class="content">
            <p class="title">HI,${mobile}</p>
            <p class="desc">您的登录邮箱已申请成功。</p>
            <p class="remind">请点击下面的链接，完成激活操作</p>
            <p class="click_prompt">点击激活链接后，您的绑定邮箱将变更为: ${emailNew}</p>
            <p class="url_link"><a href="${activeUrl}" target="_blank">${activeUrl}</a></p>
            <p class="remark">(如果点击链接没反应，请复制激活链接，粘贴到浏览器地址栏后访问)</p>
            <div class="activation_prompt">
                <p>激活链接48小时内有效</p>
                <p>激活链接将在您激活一次后失效</p>
            </div>
            <div class="signature">
                <p>应用查</p>
                <p>${sendDate}</p>
            </div>
        </div>
    </div>
</body>
</html>