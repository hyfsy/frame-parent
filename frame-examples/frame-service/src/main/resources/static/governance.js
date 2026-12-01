/* eslint-disable no-console */
(function () {
    'use strict';

    // ==================== 基础工具 ====================

    function $(id) {
        return document.getElementById(id);
    }

    function escapeHtml(value) {
        if (value === null || value === undefined) {
            return '';
        }
        return String(value)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;');
    }

    var toastTimer = null;

    function showToast(message, type) {
        var toast = $('toast');
        toast.textContent = message;
        toast.className = 'toast ' + (type === 'error' ? 'error' : 'success');
        if (toastTimer) {
            clearTimeout(toastTimer);
        }
        toastTimer = setTimeout(function () {
            toast.className = 'toast hidden';
        }, 2500);
    }

    // ==================== HTTP 封装 ====================

    /**
     * 发起 fetch 请求。params 中值为 null/undefined/'' 的键会被跳过。
     * 值为数组时按重复参数名拼接（对应 Spring 的 List<String> 绑定）。
     */
    function request(method, path, params) {
        var query = Object.keys(params || {})
            .filter(function (key) {
                var value = params[key];
                return value !== null && value !== undefined && value !== '';
            })
            .map(function (key) {
                var value = params[key];
                if (Array.isArray(value)) {
                    return value.map(function (item) {
                        return encodeURIComponent(key) + '=' + encodeURIComponent(item);
                    }).join('&');
                }
                return encodeURIComponent(key) + '=' + encodeURIComponent(value);
            })
            .join('&');
        var url = '/governance' + path + (query ? '?' + query : '');
        return fetch(url, {method: method})
            .then(function (response) {
                if (!response.ok) {
                    return response.text().then(function (text) {
                        throw new Error('HTTP ' + response.status + (text ? ' - ' + text : ''));
                    });
                }
                if (response.status === 204 || response.headers.get('Content-Length') === '0') {
                    return null;
                }
                return response.text().then(function (text) {
                    try {
                        return text ? JSON.parse(text) : null;
                    } catch (e) {
                        return text;
                    }
                });
            });
    }

    function parseTags(text) {
        if (!text) {
            return [];
        }
        return text.split(',').map(function (item) {
            return item.trim();
        }).filter(function (item) {
            return item.length > 0;
        });
    }

    // ==================== 全局区域/命名空间 ====================

    function currentRegion() {
        return $('globalRegion').value;
    }

    function currentNamespace() {
        return $('globalNamespace').value;
    }

    function fillSelect(select, items, valueKey, textKey, placeholder) {
        var previous = select.value;
        select.innerHTML = '';
        if (placeholder !== undefined) {
            var option = document.createElement('option');
            option.value = '';
            option.textContent = placeholder;
            select.appendChild(option);
        }
        items.forEach(function (item) {
            var opt = document.createElement('option');
            opt.value = item[valueKey];
            opt.textContent = typeof textKey === 'function' ? textKey(item) : (textKey ? item[textKey] : item);
            select.appendChild(opt);
        });
        var values = Array.prototype.map.call(select.options, function (opt) {
            return opt.value;
        });
        if (previous && values.indexOf(previous) >= 0) {
            select.value = previous;
        }
    }

    function loadRegions() {
        return request('GET', '/regions', {})
            .then(function (regions) {
                fillSelect($('globalRegion'), regions || [], 'id', null, '请选择区域');
                return loadNamespaces();
            });
    }

    function loadNamespaces() {
        var regionId = currentRegion();
        if (!regionId) {
            fillSelect($('globalNamespace'), [], null, null, '请先选择区域');
            return Promise.resolve();
        }
        return request('GET', '/namespaces', {regionId: regionId})
            .then(function (namespaces) {
                fillSelect($('globalNamespace'), namespaces || [], 'id', function (ns) {
                    return ns.id + (ns.name ? ' (' + ns.name + ')' : '');
                }, '请选择命名空间');
            });
    }

    // ==================== 通用表格渲染 ====================

    function renderTable(tbodyId, rows, columns) {
        var tbody = $(tbodyId);
        if (!rows || rows.length === 0) {
            tbody.innerHTML = '<tr class="empty-row"><td colspan="' + columns.length + '">暂无数据</td></tr>';
            return;
        }
        tbody.innerHTML = rows.map(function (row) {
            return '<tr>' + columns.map(function (column) {
                var value = column.render ? column.render(row) : escapeHtml(row[column.key]);
                return '<td>' + (value === '' || value === null || value === undefined ? '<span class="tag-muted">-</span>' : value) + '</td>';
            }).join('') + '</tr>';
        }).join('');
    }

    function renderBool(value) {
        if (value === true) {
            return '<span class="tag-yes">是</span>';
        }
        if (value === false) {
            return '<span class="tag-no">否</span>';
        }
        return '<span class="tag-muted">-</span>';
    }

    function actionButtons(actions) {
        return actions.map(function (action) {
            return '<button class="btn small ' + (action.danger ? 'danger' : '') + '" data-action="' + action.type + '" data-id="'
                + escapeHtml(action.id) + '">' + escapeHtml(action.label) + '</button>';
        }).join(' ');
    }

    // ==================== 弹窗表单 ====================

    var modalSubmitHandler = null;

    function openModal(title, fields, onSubmit) {
        $('modalTitle').textContent = title;
        $('modalOk').textContent = '确定';
        var body = $('modalBody');
        body.innerHTML = fields.map(function (field) {
            var value = field.value === null || field.value === undefined ? '' : field.value;
            if (field.type === 'select') {
                var options = field.options.map(function (opt) {
                    var selected = String(opt.value) === String(value) ? ' selected' : '';
                    return '<option value="' + escapeHtml(opt.value) + '"' + selected + '>' + escapeHtml(opt.label) + '</option>';
                }).join('');
                return '<label>' + escapeHtml(field.label) + '<select id="' + field.id + '">' + options + '</select></label>';
            }
            if (field.type === 'textarea') {
                return '<label style="flex-direction:column;align-items:stretch">' + escapeHtml(field.label)
                    + '<textarea id="' + field.id + '" placeholder="' + escapeHtml(field.placeholder || '') + '">'
                    + escapeHtml(value) + '</textarea></label>';
            }
            var inputType = field.type === 'number' ? 'number' : 'text';
            return '<label>' + escapeHtml(field.label) + '<input id="' + field.id + '" type="' + inputType
                + '" value="' + escapeHtml(value) + '" placeholder="' + escapeHtml(field.placeholder || '') + '"></label>';
        }).join('');
        modalSubmitHandler = onSubmit;
        $('modalMask').classList.remove('hidden');
    }

    function closeModal() {
        $('modalMask').classList.add('hidden');
        modalSubmitHandler = null;
    }

    function readModal(fields) {
        var result = {};
        fields.forEach(function (field) {
            var element = $(field.id);
            var value = element ? element.value.trim() : '';
            result[field.name] = value;
        });
        return result;
    }

    // 字段定义中 select 的 value 为 '' 表示"不传"，提交时统一过滤
    function submitModal() {
        if (modalSubmitHandler) {
            modalSubmitHandler();
        }
    }

    // ==================== Tab: 命名空间 ====================

    function loadNamespaceTable() {
        var regionId = currentRegion();
        if (!regionId) {
            showToast('请先在顶栏选择区域', 'error');
            return;
        }
        request('GET', '/namespaces', {
            regionId: regionId,
            name: $('nsQueryName').value.trim(),
            tags: parseTags($('nsQueryTags').value)
        }).then(function (rows) {
            renderTable('nsTableBody', rows, [
                {key: 'regionId'},
                {key: 'id'},
                {key: 'name'},
                {key: 'describe'},
                {key: 'tags'},
                {
                    key: 'actions', render: function (row) {
                        return actionButtons([
                            {type: 'ns-edit', label: '编辑', id: row.id},
                            {type: 'ns-delete', label: '删除', id: row.id, danger: true}
                        ]);
                    }
                }
            ]);
        }).catch(function (error) {
            showToast('加载命名空间失败: ' + error.message, 'error');
        });
    }

    function openNamespaceEditor(namespace) {
        var fields = [
            {id: 'nsFormId', name: 'id', label: 'ID（留空自动生成）', value: namespace ? namespace.id : '', placeholder: '如 frame-dev'},
            {id: 'nsFormName', name: 'name', label: '名称（必填）', value: namespace ? namespace.name : ''},
            {id: 'nsFormDescribe', name: 'describe', label: '描述（必填）', value: namespace ? namespace.describe : ''},
            {id: 'nsFormTags', name: 'tags', label: '标签', value: namespace ? namespace.tags : '', placeholder: 'k1:v1,k2:v2'}
        ];
        openModal(namespace ? '编辑命名空间' : '新增命名空间', fields, function () {
            var values = readModal(fields);
            if (!values.name) {
                showToast('名称不能为空', 'error');
                return;
            }
            if (!values.describe) {
                showToast('描述不能为空', 'error');
                return;
            }
            request('POST', '/namespace', {
                regionId: currentRegion(),
                id: values.id,
                name: values.name,
                describe: values.describe,
                tags: values.tags
            }).then(function () {
                closeModal();
                showToast('保存成功');
                loadNamespaces();
                loadNamespaceTable();
            }).catch(function (error) {
                showToast('保存失败: ' + error.message, 'error');
            });
        });
    }

    // ==================== Tab: 应用 ====================

    function loadApplicationTable() {
        var regionId = currentRegion();
        if (!regionId) {
            showToast('请先在顶栏选择区域', 'error');
            return;
        }
        request('GET', '/applications', {
            regionId: regionId,
            namespaceId: $('appQueryNamespaceId').value.trim() || currentNamespace(),
            appName: $('appQueryName').value.trim(),
            appId: $('appQueryId').value.trim(),
            sentinelEnable: $('appQuerySentinel').value,
            switchEnable: $('appQuerySwitch').value,
            tags: parseTags($('appQueryTags').value)
        }).then(function (rows) {
            renderTable('appTableBody', rows, [
                {key: 'regionId'},
                {key: 'namespaceId'},
                {key: 'id'},
                {key: 'name'},
                {key: 'source'},
                {key: 'sentinelEnable', render: renderBool},
                {key: 'switchEnable', render: renderBool},
                {key: 'tags'},
                {
                    key: 'actions', render: function (row) {
                        return actionButtons([
                            {type: 'app-edit', label: '编辑', id: row.id},
                            {type: 'app-delete', label: '删除', id: row.id, danger: true}
                        ]);
                    }
                }
            ]);
        }).catch(function (error) {
            showToast('加载应用失败: ' + error.message, 'error');
        });
    }

    function openApplicationEditor(application) {
        var fields = [
            {id: 'appFormNamespaceId', name: 'namespaceId', label: '命名空间 ID（必填）', value: application ? application.namespaceId : currentNamespace()},
            {id: 'appFormId', name: 'id', label: 'ID（留空自动生成）', value: application ? application.id : ''},
            {id: 'appFormName', name: 'name', label: '名称（必填）', value: application ? application.name : ''},
            {id: 'appFormSource', name: 'source', label: '来源', value: application ? application.source : ''},
            {
                id: 'appFormSentinel', name: 'sentinelEnable', label: 'Sentinel 启用', type: 'select', value: application ? application.sentinelEnable : '',
                options: [{value: '', label: '不设置'}, {value: 'true', label: '是'}, {value: 'false', label: '否'}]
            },
            {
                id: 'appFormSwitch', name: 'switchEnable', label: '开关启用', type: 'select', value: application ? application.switchEnable : '',
                options: [{value: '', label: '不设置'}, {value: 'true', label: '是'}, {value: 'false', label: '否'}]
            },
            {id: 'appFormTags', name: 'tags', label: '标签', value: application ? application.tags : '', placeholder: 'k1:v1,k2:v2'}
        ];
        openModal(application ? '编辑应用' : '新增应用', fields, function () {
            var values = readModal(fields);
            if (!values.namespaceId) {
                showToast('命名空间 ID 不能为空', 'error');
                return;
            }
            if (!values.name) {
                showToast('名称不能为空', 'error');
                return;
            }
            request('POST', '/application', {
                regionId: currentRegion(),
                namespaceId: values.namespaceId,
                id: values.id,
                name: values.name,
                source: values.source,
                sentinelEnable: values.sentinelEnable,
                switchEnable: values.switchEnable,
                tags: values.tags
            }).then(function () {
                closeModal();
                showToast('保存成功');
                loadApplicationTable();
            }).catch(function (error) {
                showToast('保存失败: ' + error.message, 'error');
            });
        });
    }

    // ==================== Tab: 应用实例 ====================

    function loadInstanceTable() {
        var regionId = currentRegion();
        if (!regionId) {
            showToast('请先在顶栏选择区域', 'error');
            return;
        }
        request('GET', '/applicationInstances', {
            regionId: regionId,
            namespaceId: $('instQueryNamespaceId').value.trim() || currentNamespace(),
            appName: $('instQueryAppName').value.trim(),
            tags: parseTags($('instQueryTags').value)
        }).then(function (rows) {
            renderTable('instTableBody', rows, [
                {key: 'appId'},
                {key: 'ip'},
                {key: 'port'},
                {key: 'tags'}
            ]);
        }).catch(function (error) {
            showToast('加载应用实例失败: ' + error.message, 'error');
        });
    }

    // ==================== Tab: 泳道组 ====================

    function loadGroupTable() {
        var regionId = currentRegion();
        if (!regionId) {
            showToast('请先在顶栏选择区域', 'error');
            return;
        }
        request('GET', '/swimmingLaneGroups', {
            regionId: regionId,
            namespaceId: $('groupQueryNamespaceId').value.trim() || currentNamespace()
        }).then(function (rows) {
            renderTable('groupTableBody', rows, [
                {key: 'id'},
                {key: 'name'},
                {
                    key: 'status', render: function (row) {
                        if (row.status === 1) {
                            return '<span class="tag-yes">生效</span>';
                        }
                        if (row.status === 0) {
                            return '<span class="tag-no">失效</span>';
                        }
                        return '<span class="tag-muted">-</span>';
                    }
                },
                {key: 'entryAppId'},
                {key: 'appIds'},
                {key: 'messageQueueGrayEnable', render: renderBool},
                {key: 'messageQueueFilterSide'},
                {key: 'recordCanaryDetail', render: renderBool},
                {
                    key: 'canaryModel', render: function (row) {
                        if (row.canaryModel === 1) {
                            return '按比例路由';
                        }
                        if (row.canaryModel === 0) {
                            return '按请求内容路由';
                        }
                        return '<span class="tag-muted">-</span>';
                    }
                },
                {
                    key: 'actions', render: function (row) {
                        return actionButtons([
                            {type: 'group-edit', label: '编辑', id: row.id},
                            {type: 'group-delete', label: '删除', id: row.id, danger: true}
                        ]);
                    }
                }
            ]);
        }).catch(function (error) {
            showToast('加载泳道组失败: ' + error.message, 'error');
        });
    }

    function openGroupEditor(group) {
        var fields = [
            {id: 'groupFormNamespaceId', name: 'namespaceId', label: '命名空间 ID（必填）', value: group ? group.namespaceId : currentNamespace()},
            {id: 'groupFormId', name: 'id', label: 'ID（编辑时使用）', type: 'number', value: group ? group.id : ''},
            {id: 'groupFormName', name: 'name', label: '名称（必填）', value: group ? group.name : ''},
            {
                id: 'groupFormStatus', name: 'status', label: '状态', type: 'select', value: group ? group.status : '',
                options: [{value: '', label: '不设置'}, {value: '1', label: '生效'}, {value: '0', label: '失效'}]
            },
            {id: 'groupFormEntryAppId', name: 'entryAppId', label: '入口应用 ID', value: group ? group.entryAppId : '', placeholder: 'mse:xxx / apig:xxx'},
            {id: 'groupFormAppIds', name: 'appIds', label: '包含应用 ID（逗号分隔）', value: group ? group.appIds : ''},
            {
                id: 'groupFormMqGray', name: 'messageQueueGrayEnable', label: 'MQ 灰度启用', type: 'select', value: group ? group.messageQueueGrayEnable : '',
                options: [{value: '', label: '不设置'}, {value: 'true', label: '是'}, {value: 'false', label: '否'}]
            },
            {
                id: 'groupFormMqFilterSide', name: 'messageQueueFilterSide', label: 'MQ 过滤侧', type: 'select', value: group ? group.messageQueueFilterSide : '',
                options: [{value: '', label: '不设置'}, {value: 'SERVER', label: 'Server'}, {value: 'CLIENT', label: 'Client'}]
            },
            {
                id: 'groupFormRecordDetail', name: 'recordCanaryDetail', label: '记录请求详情', type: 'select', value: group ? group.recordCanaryDetail : '',
                options: [{value: '', label: '不设置'}, {value: 'true', label: '是'}, {value: 'false', label: '否'}]
            },
            {
                id: 'groupFormCanaryModel', name: 'canaryModel', label: '金丝雀模型', type: 'select', value: group ? group.canaryModel : '',
                options: [{value: '', label: '不设置'}, {value: '0', label: '按请求内容路由'}, {value: '1', label: '按比例路由'}]
            }
        ];
        openModal(group ? '编辑泳道组' : '新增泳道组', fields, function () {
            var values = readModal(fields);
            if (!values.namespaceId) {
                showToast('命名空间 ID 不能为空', 'error');
                return;
            }
            if (!values.name) {
                showToast('名称不能为空', 'error');
                return;
            }
            request('POST', '/swimmingLaneGroup', {
                regionId: currentRegion(),
                namespaceId: values.namespaceId,
                id: values.id,
                name: values.name,
                status: values.status,
                entryAppId: values.entryAppId,
                appIds: values.appIds,
                messageQueueGrayEnable: values.messageQueueGrayEnable,
                messageQueueFilterSide: values.messageQueueFilterSide,
                recordCanaryDetail: values.recordCanaryDetail,
                canaryModel: values.canaryModel
            }).then(function () {
                closeModal();
                showToast('保存成功');
                loadGroupTable();
            }).catch(function (error) {
                showToast('保存失败: ' + error.message, 'error');
            });
        });
    }

    // ==================== Tab: 泳道 ====================

    function loadLaneTable() {
        var regionId = currentRegion();
        if (!regionId) {
            showToast('请先在顶栏选择区域', 'error');
            return;
        }
        var groupId = $('laneQueryGroupId').value.trim();
        if (!groupId) {
            $('laneTableBody').innerHTML = '<tr class="empty-row"><td colspan="7">请先填写泳道组 ID</td></tr>';
            return;
        }
        request('GET', '/swimmingLanes', {
            regionId: regionId,
            namespaceId: $('laneQueryNamespaceId').value.trim() || currentNamespace(),
            groupId: groupId
        }).then(function (rows) {
            renderTable('laneTableBody', rows, [
                {key: 'id'},
                {key: 'name'},
                {key: 'groupId'},
                {key: 'tag'},
                {key: 'enable', render: renderBool},
                {key: 'enableRules', render: renderBool},
                {
                    key: 'actions', render: function (row) {
                        return actionButtons([
                            {type: 'lane-edit', label: '编辑', id: row.id},
                            {type: 'lane-delete', label: '删除', id: row.id, danger: true}
                        ]);
                    }
                }
            ]);
        }).catch(function (error) {
            showToast('加载泳道失败: ' + error.message, 'error');
        });
    }

    function loadLaneDetail() {
        var regionId = currentRegion();
        var laneId = $('laneDetailId').value.trim();
        if (!regionId || !laneId) {
            showToast('请先选择区域并填写泳道 ID', 'error');
            return;
        }
        request('GET', '/swimmingLane', {
            regionId: regionId,
            namespaceId: $('laneQueryNamespaceId').value.trim() || currentNamespace(),
            laneId: laneId
        }).then(function (lane) {
            openLaneEditor(lane);
        }).catch(function (error) {
            showToast('查询泳道失败: ' + error.message, 'error');
        });
    }

    function openLaneEditor(lane, presetGroupId) {
        var fields = [
            {id: 'laneFormNamespaceId', name: 'namespaceId', label: '命名空间 ID（必填）', value: (lane && lane.namespaceId) || currentNamespace() || ''},
            {id: 'laneFormId', name: 'id', label: 'ID（编辑时使用）', type: 'number', value: lane ? lane.id : ''},
            {id: 'laneFormName', name: 'name', label: '名称（必填）', value: lane ? lane.name : ''},
            {id: 'laneFormGroupId', name: 'groupId', label: '泳道组 ID', type: 'number', value: lane ? lane.groupId : (presetGroupId || $('laneQueryGroupId').value.trim())},
            {id: 'laneFormTag', name: 'tag', label: '目标标签', value: lane ? lane.tag : ''},
            {
                id: 'laneFormEnable', name: 'enable', label: '启用', type: 'select', value: lane ? lane.enable : '',
                options: [{value: '', label: '不设置'}, {value: 'true', label: '是'}, {value: 'false', label: '否'}]
            },
            {
                id: 'laneFormEnableRules', name: 'enableRules', label: '启用规则', type: 'select', value: lane ? lane.enableRules : '',
                options: [{value: '', label: '不设置'}, {value: 'true', label: '是'}, {value: 'false', label: '否'}]
            },
            {
                id: 'laneFormEntryRules', name: 'entryRules', label: '入口规则 JSON', type: 'textarea', value: lane ? lane.entryRules : '',
                placeholder: '[{"paths":["/send"],"restItems":[{"type":"HEADER","name":"account","condition":"EXACT","value":"hyf1"}]}]'
            }
        ];
        openModal(lane ? '编辑泳道' : '新增泳道', fields, function () {
            var values = readModal(fields);
            if (!values.namespaceId) {
                showToast('命名空间 ID 不能为空', 'error');
                return;
            }
            if (!values.name) {
                showToast('名称不能为空', 'error');
                return;
            }
            if (values.entryRules) {
                try {
                    JSON.parse(values.entryRules);
                } catch (e) {
                    showToast('入口规则不是合法 JSON', 'error');
                    return;
                }
            }
            request('POST', '/swimmingLane', {
                regionId: currentRegion(),
                namespaceId: values.namespaceId,
                id: values.id,
                name: values.name,
                groupId: values.groupId,
                tag: values.tag,
                enable: values.enable,
                enableRules: values.enableRules,
                entryRules: values.entryRules
            }).then(function () {
                closeModal();
                showToast('保存成功');
                loadLaneTable();
            }).catch(function (error) {
                showToast('保存失败: ' + error.message, 'error');
            });
        });
    }

    // ==================== Tab: 标签策略 ====================

    function loadPolicyTable() {
        var regionId = currentRegion();
        if (!regionId) {
            showToast('请先在顶栏选择区域', 'error');
            return;
        }
        var appName = $('policyQueryAppName').value.trim();
        if (!appName) {
            $('policyTableBody').innerHTML = '<tr class="empty-row"><td colspan="7">请填写应用名称（接口必填参数）</td></tr>';
            return;
        }
        request('GET', '/tagPolicies', {
            regionId: regionId,
            namespaceId: currentNamespace(),
            source: $('policyQuerySource').value.trim(),
            appName: appName
        }).then(function (rows) {
            renderTable('policyTableBody', rows, [
                {key: 'id'},
                {key: 'appName'},
                {key: 'enable', render: renderBool},
                {key: 'rate'},
                {key: 'remove', render: renderBool},
                {key: 'rules'},
                {
                    key: 'actions', render: function (row) {
                        return actionButtons([
                            {type: 'policy-edit', label: '编辑', id: row.id},
                            {type: 'policy-delete', label: '删除', id: row.id, danger: true}
                        ]);
                    }
                }
            ]);
        }).catch(function (error) {
            showToast('加载标签策略失败: ' + error.message, 'error');
        });
    }

    function openPolicyEditor(policy) {
        var fields = [
            {id: 'policyFormNamespaceId', name: 'namespaceId', label: '命名空间 ID（必填）', value: policy ? policy.namespaceId : currentNamespace()},
            {id: 'policyFormId', name: 'id', label: 'ID（编辑时使用）', type: 'number', value: policy ? policy.id : ''},
            {id: 'policyFormAppName', name: 'appName', label: '应用名称（必填）', value: policy ? policy.appName : ''},
            {
                id: 'policyFormRules', name: 'rules', label: '规则 JSON', type: 'textarea', value: policy ? policy.rules : '',
                placeholder: '[{"k":"v"}]'
            },
            {
                id: 'policyFormEnable', name: 'enable', label: '启用', type: 'select', value: policy ? policy.enable : '',
                options: [{value: '', label: '不设置'}, {value: 'true', label: '是'}, {value: 'false', label: '否'}]
            },
            {id: 'policyFormRate', name: 'rate', label: '比例（0-100）', type: 'number', value: policy ? policy.rate : ''},
            {
                id: 'policyFormRemove', name: 'remove', label: '移除', type: 'select', value: policy ? policy.remove : '',
                options: [{value: '', label: '不设置'}, {value: 'true', label: '是'}, {value: 'false', label: '否'}]
            }
        ];
        openModal(policy ? '编辑标签策略' : '新增标签策略', fields, function () {
            var values = readModal(fields);
            if (!values.namespaceId) {
                showToast('命名空间 ID 不能为空', 'error');
                return;
            }
            if (!values.appName) {
                showToast('应用名称不能为空', 'error');
                return;
            }
            if (values.rules) {
                try {
                    JSON.parse(values.rules);
                } catch (e) {
                    showToast('规则不是合法 JSON', 'error');
                    return;
                }
            }
            request('POST', '/tagPolicy', {
                regionId: currentRegion(),
                namespaceId: values.namespaceId,
                id: values.id,
                appName: values.appName,
                rules: values.rules,
                enable: values.enable,
                rate: values.rate,
                remove: values.remove
            }).then(function () {
                closeModal();
                showToast('保存成功');
                loadPolicyTable();
            }).catch(function (error) {
                showToast('保存失败: ' + error.message, 'error');
            });
        });
    }

    // ==================== Tab: 原始接口 ====================

    function sendRaw() {
        var method = $('rawMethod').value;
        var path = $('rawPath').value.trim();
        var query = $('rawQuery').value.trim();
        var url = path + (query ? '?' + query : '');
        $('rawResult').textContent = method + ' ' + url + '\n请求中...';
        fetch(url, {method: method})
            .then(function (response) {
                return response.text().then(function (text) {
                    return {status: response.status, body: text};
                });
            })
            .then(function (result) {
                var output = 'HTTP ' + result.status + '\n';
                if (result.body) {
                    try {
                        output += JSON.stringify(JSON.parse(result.body), null, 2);
                    } catch (e) {
                        output += result.body;
                    }
                }
                $('rawResult').textContent = output;
            })
            .catch(function (error) {
                $('rawResult').textContent = '请求失败: ' + error.message;
            });
    }

    // ==================== 删除与编辑事件分发 ====================

    var pendingDelete = null;

    function confirmDelete(message, onConfirm) {
        pendingDelete = onConfirm;
        openModal('确认删除', [
            {id: 'deleteConfirmText', name: 'text', label: '', value: message, type: 'textarea'}
        ], function () {
            var handler = pendingDelete;
            pendingDelete = null;
            closeModal();
            if (handler) {
                handler();
            }
        });
        $('modalOk').textContent = '确认删除';
    }


    var tableActions = {
        'ns-edit': function (regionId, namespaceId) {
            request('GET', '/namespace', {regionId: regionId, namespaceId: namespaceId})
                .then(openNamespaceEditor)
                .catch(function (error) {
                    showToast('查询命名空间失败: ' + error.message, 'error');
                });
        },
        'ns-delete': function (regionId, namespaceId) {
            confirmDelete('确定删除命名空间 ' + namespaceId + ' 吗？', function () {
                request('DELETE', '/namespace', {regionId: regionId, namespaceId: namespaceId})
                    .then(function () {
                        showToast('删除成功');
                        loadNamespaces();
                        loadNamespaceTable();
                    })
                    .catch(function (error) {
                        showToast('删除失败: ' + error.message, 'error');
                    });
            });
        },
        'app-edit': function (regionId, appId) {
            request('GET', '/applications', {regionId: regionId, appId: appId})
                .then(function (rows) {
                    if (rows && rows.length > 0) {
                        openApplicationEditor(rows[0]);
                    } else {
                        showToast('未找到该应用', 'error');
                    }
                })
                .catch(function (error) {
                    showToast('查询应用失败: ' + error.message, 'error');
                });
        },
        'app-delete': function (regionId, appId) {
            confirmDelete('确定删除应用 ' + appId + ' 吗？', function () {
                request('DELETE', '/application', {regionId: regionId, appId: appId})
                    .then(function () {
                        showToast('删除成功');
                        loadApplicationTable();
                    })
                    .catch(function (error) {
                        showToast('删除失败: ' + error.message, 'error');
                    });
            });
        },
        'group-edit': function (regionId, groupId) {
            request('GET', '/swimmingLaneGroups', {regionId: regionId, namespaceId: $('groupQueryNamespaceId').value.trim() || currentNamespace()})
                .then(function (rows) {
                    var group = (rows || []).filter(function (item) {
                        return String(item.id) === String(groupId);
                    })[0];
                    if (group) {
                        openGroupEditor(group);
                    } else {
                        showToast('未找到该泳道组', 'error');
                    }
                })
                .catch(function (error) {
                    showToast('查询泳道组失败: ' + error.message, 'error');
                });
        },
        'group-delete': function (regionId, groupId) {
            confirmDelete('确定删除泳道组 ' + groupId + ' 吗？', function () {
                request('DELETE', '/swimmingLaneGroup', {
                    regionId: regionId,
                    namespaceId: $('groupQueryNamespaceId').value.trim() || currentNamespace(),
                    groupId: groupId
                }).then(function () {
                    showToast('删除成功');
                    loadGroupTable();
                }).catch(function (error) {
                    showToast('删除失败: ' + error.message, 'error');
                });
            });
        },
        'lane-edit': function (regionId, laneId) {
            request('GET', '/swimmingLane', {
                regionId: regionId,
                namespaceId: $('laneQueryNamespaceId').value.trim() || currentNamespace(),
                laneId: laneId
            }).then(openLaneEditor).catch(function (error) {
                showToast('查询泳道失败: ' + error.message, 'error');
            });
        },
        'lane-delete': function (regionId, laneId) {
            confirmDelete('确定删除泳道 ' + laneId + ' 吗？', function () {
                request('DELETE', '/swimmingLane', {
                    regionId: regionId,
                    namespaceId: $('laneQueryNamespaceId').value.trim() || currentNamespace(),
                    laneId: laneId
                }).then(function () {
                    showToast('删除成功');
                    loadLaneTable();
                }).catch(function (error) {
                    showToast('删除失败: ' + error.message, 'error');
                });
            });
        },
        'policy-edit': function (regionId, policyId) {
            var appName = $('policyQueryAppName').value.trim();
            if (!appName) {
                showToast('请先在查询条件中填写应用名称', 'error');
                return;
            }
            request('GET', '/tagPolicies', {
                regionId: regionId,
                namespaceId: currentNamespace(),
                appName: appName
            }).then(function (rows) {
                var policy = (rows || []).filter(function (item) {
                    return String(item.id) === String(policyId);
                })[0];
                if (policy) {
                    openPolicyEditor(policy);
                } else {
                    showToast('未找到该标签策略', 'error');
                }
            }).catch(function (error) {
                showToast('查询标签策略失败: ' + error.message, 'error');
            });
        },
        'policy-delete': function (regionId, policyId) {
            confirmDelete('确定删除标签策略 ' + policyId + ' 吗？（提交 remove=true）', function () {
                request('POST', '/tagPolicy', {
                    regionId: regionId,
                    namespaceId: currentNamespace(),
                    id: policyId,
                    remove: 'true'
                }).then(function () {
                    showToast('删除成功');
                    loadPolicyTable();
                }).catch(function (error) {
                    showToast('删除失败: ' + error.message, 'error');
                });
            });
        }
    };

    function handleTableAction(event) {
        var button = event.target;
        while (button && button.tagName !== 'BUTTON') {
            button = button.parentElement;
        }
        if (!button || !button.dataset.action) {
            return;
        }
        var action = tableActions[button.dataset.action];
        if (action) {
            action(currentRegion(), button.dataset.id);
        }
    }

    // ==================== 初始化 ====================

    function initTabs() {
        document.querySelectorAll('.tab').forEach(function (tab) {
            tab.addEventListener('click', function () {
                document.querySelectorAll('.tab').forEach(function (item) {
                    item.classList.remove('active');
                });
                document.querySelectorAll('.panel').forEach(function (panel) {
                    panel.classList.remove('active');
                });
                tab.classList.add('active');
                $(tab.dataset.tab).classList.add('active');
            });
        });
    }

    function init() {
        initTabs();

        $('btnRefreshMeta').addEventListener('click', function () {
            loadRegions().then(function () {
                showToast('已刷新');
            });
        });
        $('globalRegion').addEventListener('change', function () {
            loadNamespaces().then(loadNamespaceTable);
        });
        $('globalNamespace').addEventListener('change', function () {
            loadNamespaceTable();
        });

        $('btnCreateRegion').addEventListener('click', function () {
            openModal('新增区域', [
                {id: 'regionFormId', name: 'regionId', label: '区域 ID（必填）', value: '', placeholder: '如 cn-east-1'}
            ], function () {
                var regionId = $('regionFormId').value.trim();
                if (!regionId) {
                    showToast('区域 ID 不能为空', 'error');
                    return;
                }
                request('POST', '/region', {regionId: regionId}).then(function () {
                    closeModal();
                    showToast('创建成功');
                    loadRegions();
                }).catch(function (error) {
                    showToast('创建失败: ' + error.message, 'error');
                });
            });
        });
        $('btnDeleteRegion').addEventListener('click', function () {
            var regionId = currentRegion();
            if (!regionId) {
                showToast('请先选择区域', 'error');
                return;
            }
            confirmDelete('确定删除区域 ' + regionId + ' 吗？其下命名空间数据可能受影响。', function () {
                request('DELETE', '/region', {regionId: regionId}).then(function () {
                    showToast('删除成功');
                    loadRegions();
                }).catch(function (error) {
                    showToast('删除失败: ' + error.message, 'error');
                });
            });
        });
        $('btnCreateNamespace').addEventListener('click', function () {
            if (!currentRegion()) {
                showToast('请先选择区域', 'error');
                return;
            }
            openNamespaceEditor(null);
        });
        $('btnDeleteNamespace').addEventListener('click', function () {
            var regionId = currentRegion();
            var namespaceId = currentNamespace();
            if (!regionId || !namespaceId) {
                showToast('请先选择区域和命名空间', 'error');
                return;
            }
            confirmDelete('确定删除命名空间 ' + namespaceId + ' 吗？', function () {
                request('DELETE', '/namespace', {regionId: regionId, namespaceId: namespaceId}).then(function () {
                    showToast('删除成功');
                    loadNamespaces().then(loadNamespaceTable);
                }).catch(function (error) {
                    showToast('删除失败: ' + error.message, 'error');
                });
            });
        });

        $('nsQuery').addEventListener('click', loadNamespaceTable);
        $('nsReload').addEventListener('click', loadNamespaceTable);
        $('nsTableBody').addEventListener('click', handleTableAction);

        $('appQuery').addEventListener('click', loadApplicationTable);
        $('appReload').addEventListener('click', loadApplicationTable);
        $('appCreate').addEventListener('click', function () {
            if (!currentRegion()) {
                showToast('请先选择区域', 'error');
                return;
            }
            openApplicationEditor(null);
        });
        $('appTableBody').addEventListener('click', handleTableAction);

        $('instQuery').addEventListener('click', loadInstanceTable);
        $('instReload').addEventListener('click', loadInstanceTable);

        $('groupQuery').addEventListener('click', loadGroupTable);
        $('groupReload').addEventListener('click', loadGroupTable);
        $('groupCreate').addEventListener('click', function () {
            if (!currentRegion()) {
                showToast('请先选择区域', 'error');
                return;
            }
            openGroupEditor(null);
        });
        $('groupTableBody').addEventListener('click', handleTableAction);
        $('groupTagQuery').addEventListener('click', function () {
            var groupId = $('groupTagGroupId').value.trim();
            if (!currentRegion() || !groupId) {
                showToast('请先选择区域并填写泳道组 ID', 'error');
                return;
            }
            request('GET', '/swimmingLaneGroupTags', {
                regionId: currentRegion(),
                namespaceId: currentNamespace(),
                groupId: groupId
            }).then(function (tags) {
                $('groupTagResult').textContent = JSON.stringify(tags, null, 2);
            }).catch(function (error) {
                $('groupTagResult').textContent = '查询失败: ' + error.message;
            });
        });
        $('groupAppQuery').addEventListener('click', function () {
            var groupId = $('groupTagGroupId').value.trim();
            if (!currentRegion() || !groupId) {
                showToast('请先选择区域并填写泳道组 ID', 'error');
                return;
            }
            if (!currentNamespace()) {
                showToast('请先在顶栏选择命名空间', 'error');
                return;
            }
            request('GET', '/applicationsBySwimmingLaneGroupTags', {
                regionId: currentRegion(),
                namespaceId: currentNamespace(),
                groupId: groupId
            }).then(function (apps) {
                $('groupTagResult').textContent = JSON.stringify(apps, null, 2);
            }).catch(function (error) {
                $('groupTagResult').textContent = '查询失败: ' + error.message;
            });
        });

        $('laneQuery').addEventListener('click', loadLaneTable);
        $('laneReload').addEventListener('click', loadLaneTable);
        $('laneDetailQuery').addEventListener('click', loadLaneDetail);
        $('laneCreate').addEventListener('click', function () {
            if (!currentRegion()) {
                showToast('请先选择区域', 'error');
                return;
            }
            openLaneEditor(null);
        });
        $('laneTableBody').addEventListener('click', handleTableAction);

        $('policyQuery').addEventListener('click', loadPolicyTable);
        $('policyReload').addEventListener('click', loadPolicyTable);
        $('policyCreate').addEventListener('click', function () {
            if (!currentRegion()) {
                showToast('请先选择区域', 'error');
                return;
            }
            openPolicyEditor(null);
        });
        $('policyTableBody').addEventListener('click', handleTableAction);

        $('rawSend').addEventListener('click', sendRaw);

        $('modalCancel').addEventListener('click', closeModal);
        $('modalOk').addEventListener('click', submitModal);
        $('modalMask').addEventListener('click', function (event) {
            if (event.target === $('modalMask')) {
                closeModal();
            }
        });

        loadRegions().then(loadNamespaceTable);
    }

    document.addEventListener('DOMContentLoaded', init);
})();
