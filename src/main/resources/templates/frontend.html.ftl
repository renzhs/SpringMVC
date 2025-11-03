<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${table.entityName}列表</title>
    <!-- 引入Bootstrap CSS -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <!-- 引入jQuery -->
    <script src="https://cdn.jsdelivr.net/npm/jquery@3.6.0/dist/jquery.min.js"></script>
    <!-- 引入Bootstrap JS -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <!-- 引入SweetAlert2 -->
    <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11.7.12/dist/sweetalert2.all.min.js"></script>
    <style>
        .table-container {
            margin: 20px auto;
            max-width: 1200px;
        }
        .form-container {
            max-width: 600px;
            margin: 20px auto;
        }
    </style>
</head>
<body>
    <div class="container-fluid">
        <!-- 页面标题 -->
        <div class="row mt-4">
            <div class="col-12">
                <h2>${table.entityName}管理</h2>
            </div>
        </div>
        
        <!-- 操作按钮 -->
        <div class="row mt-3">
            <div class="col-12">
                <button class="btn btn-primary" onclick="openAddModal()">添加${table.entityName}</button>
            </div>
        </div>
        
        <!-- 数据表格 -->
        <div class="row mt-3">
            <div class="col-12">
                <div class="table-container">
                    <table id="dataTable" class="table table-striped table-bordered">
                        <thead>
                            <tr>
                                <th>序号</th>
                                <#list table.fields as field>
                                    <th>${field.comment!field.name}</th>
                                </#list>
                                <th>操作</th>
                            </tr>
                        </thead>
                        <tbody id="tableBody">
                            <!-- 数据将通过AJAX加载 -->
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
        
        <!-- 分页控件 -->
        <div class="row mt-3">
            <div class="col-12">
                <nav aria-label="Page navigation">
                    <ul class="pagination justify-content-center" id="pagination"></ul>
                </nav>
            </div>
        </div>
    </div>
    
    <!-- 添加/编辑模态框 -->
    <div class="modal fade" id="dataModal" tabindex="-1" aria-labelledby="dataModalLabel" aria-hidden="true">
        <div class="modal-dialog">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title" id="dataModalLabel">添加${table.entityName}</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <div class="modal-body">
                    <form id="dataForm">
                        <#list table.fields as field>
                            <#if !field.keyFlag || field.keyFlag && field.keyIdentityFlag>
                                <div class="mb-3">
                                    <label for="${field.name}" class="form-label">${field.comment!field.name}</label>
                                    <#if field.type == "java.lang.String">
                                        <input type="text" class="form-control" id="${field.name}" name="${field.propertyName}" required>
                                    <#elseif field.type == "java.lang.Integer" || field.type == "java.lang.Long" || field.type == "java.lang.Double">
                                        <input type="number" class="form-control" id="${field.name}" name="${field.propertyName}" required>
                                    <#elseif field.type == "java.util.Date" || field.type == "java.sql.Date" || field.type == "java.sql.Timestamp">
                                        <input type="datetime-local" class="form-control" id="${field.name}" name="${field.propertyName}" required>
                                    <#else>
                                        <input type="text" class="form-control" id="${field.name}" name="${field.propertyName}" required>
                                    </#if>
                                </div>
                            </#if>
                        </#list>
                    </form>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">关闭</button>
                    <button type="button" class="btn btn-primary" onclick="saveData()">保存</button>
                </div>
            </div>
        </div>
    </div>
    
    <script>
        // 全局变量
        var currentPage = 1;
        var pageSize = 10;
        var totalPages = 1;
        var editingId = null;
        
        // 页面加载完成后初始化
        $(document).ready(function() {
            loadData();
        });
        
        // 加载数据
        function loadData() {
            $.ajax({
                url: '${table.controllerPath}/${table.entityPath}/list',
                type: 'GET',
                data: {
                    page: currentPage,
                    size: pageSize
                },
                success: function(response) {
                    renderTable(response.data);
                    renderPagination(response.total);
                },
                error: function() {
                    Swal.fire('错误', '加载数据失败', 'error');
                }
            });
        }
        
        // 渲染表格
        function renderTable(data) {
            var tbody = $('#tableBody');
            tbody.empty();
            
            if (data.length === 0) {
                tbody.append('<tr><td colspan="${table.fields?size + 2}" class="text-center">没有数据</td></tr>');
                return;
            }
            
            $.each(data, function(index, item) {
                var row = '<tr>';
                row += '<td>' + ((currentPage - 1) * pageSize + index + 1) + '</td>';
                
                <#list table.fields as field>
                    row += '<td>' + getItemValue(item, '${field.propertyName}') + '</td>';
                </#list>
                
                row += '<td>';
                row += '<button class="btn btn-sm btn-primary" onclick="openEditModal(' + JSON.stringify(item) + ')">编辑</button>&nbsp;';
                row += '<button class="btn btn-sm btn-danger" onclick="deleteData(' + item.id + ')">删除</button>';
                row += '</td>';
                row += '</tr>';
                
                tbody.append(row);
            });
        }
        
        // 获取对象属性值（支持嵌套属性）
        function getItemValue(item, propertyName) {
            var properties = propertyName.split('.');
            var value = item;
            
            for (var i = 0; i < properties.length; i++) {
                if (value && value.hasOwnProperty(properties[i])) {
                    value = value[properties[i]];
                } else {
                    value = '';
                    break;
                }
            }
            
            // 格式化日期
            if (typeof value === 'string' && value.match(/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}/)) {
                value = value.replace('T', ' ').substring(0, 19);
            }
            
            return value || '';
        }
        
        // 渲染分页
        function renderPagination(total) {
            totalPages = Math.ceil(total / pageSize);
            var pagination = $('#pagination');
            pagination.empty();
            
            // 上一页按钮
            var prevBtn = '<li class="page-item ' + (currentPage === 1 ? 'disabled' : '') + '">' +
                '<a class="page-link" href="#" onclick="goToPage(' + (currentPage - 1) + ')">上一页</a>' +
                '</li>';
            pagination.append(prevBtn);
            
            // 页码按钮
            var startPage = Math.max(1, currentPage - 2);
            var endPage = Math.min(totalPages, currentPage + 2);
            
            if (startPage > 1) {
                pagination.append('<li class="page-item"><a class="page-link" href="#" onclick="goToPage(1)">1</a></li>');
                if (startPage > 2) {
                    pagination.append('<li class="page-item disabled"><a class="page-link" href="#">...</a></li>');
                }
            }
            
            for (var i = startPage; i <= endPage; i++) {
                var pageBtn = '<li class="page-item ' + (i === currentPage ? 'active' : '') + '">' +
                    '<a class="page-link" href="#" onclick="goToPage(' + i + ')">' + i + '</a>' +
                    '</li>';
                pagination.append(pageBtn);
            }
            
            if (endPage < totalPages) {
                if (endPage < totalPages - 1) {
                    pagination.append('<li class="page-item disabled"><a class="page-link" href="#">...</a></li>');
                }
                pagination.append('<li class="page-item"><a class="page-link" href="#" onclick="goToPage(' + totalPages + ')">' + totalPages + '</a></li>');
            }
            
            // 下一页按钮
            var nextBtn = '<li class="page-item ' + (currentPage === totalPages ? 'disabled' : '') + '">' +
                '<a class="page-link" href="#" onclick="goToPage(' + (currentPage + 1) + ')">下一页</a>' +
                '</li>';
            pagination.append(nextBtn);
        }
        
        // 跳转到指定页码
        function goToPage(page) {
            if (page < 1 || page > totalPages) {
                return;
            }
            currentPage = page;
            loadData();
        }
        
        // 打开添加模态框
        function openAddModal() {
            editingId = null;
            $('#dataModalLabel').text('添加${table.entityName}');
            $('#dataForm')[0].reset();
            $('#dataModal').modal('show');
        }
        
        // 打开编辑模态框
        function openEditModal(item) {
            editingId = item.id;
            $('#dataModalLabel').text('编辑${table.entityName}');
            
            // 填充表单数据
            <#list table.fields as field>
                $('#${field.name}').val(getItemValue(item, '${field.propertyName}'));
            </#list>
            
            $('#dataModal').modal('show');
        }
        
        // 保存数据
        function saveData() {
            var formData = $('#dataForm').serialize();
            var url = editingId ? '${table.controllerPath}/${table.entityPath}/update/' + editingId : '${table.controllerPath}/${table.entityPath}/save';
            var method = editingId ? 'PUT' : 'POST';
            
            $.ajax({
                url: url,
                type: method,
                data: formData,
                success: function() {
                    $('#dataModal').modal('hide');
                    Swal.fire('成功', editingId ? '数据更新成功' : '数据添加成功', 'success');
                    loadData();
                },
                error: function() {
                    Swal.fire('错误', editingId ? '数据更新失败' : '数据添加失败', 'error');
                }
            });
        }
        
        // 删除数据
        function deleteData(id) {
            Swal.fire({
                title: '确认删除?',
                text: '此操作不可恢复!',
                icon: 'warning',
                showCancelButton: true,
                confirmButtonColor: '#3085d6',
                cancelButtonColor: '#d33',
                confirmButtonText: '删除',
                cancelButtonText: '取消'
            }).then((result) => {
                if (result.isConfirmed) {
                    $.ajax({
                        url: '${table.controllerPath}/${table.entityPath}/delete/' + id,
                        type: 'DELETE',
                        success: function() {
                            Swal.fire('成功', '数据删除成功', 'success');
                            loadData();
                        },
                        error: function() {
                            Swal.fire('错误', '数据删除失败', 'error');
                        }
                    });
                }
            });
        }
    </script>
</body>
</html>