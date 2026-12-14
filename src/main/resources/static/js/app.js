(function () {
    const savedTheme = localStorage.getItem('autoflow-theme') || 'light';
    document.documentElement.setAttribute('data-theme', savedTheme);

    document.addEventListener('DOMContentLoaded', () => {
        const themeBtn = document.getElementById('themeToggleBtn');
        if (themeBtn) {
            updateThemeIcon(themeBtn, savedTheme);
            themeBtn.addEventListener('click', () => {
                const current = document.documentElement.getAttribute('data-theme');
                const next = current === 'dark' ? 'light' : 'dark';
                document.documentElement.setAttribute('data-theme', next);
                localStorage.setItem('autoflow-theme', next);
                updateThemeIcon(themeBtn, next);
            });
        }

        initSimulator();
        initAuthTabs();
    });

    function updateThemeIcon(btn, theme) {
        btn.textContent = theme === 'dark' ? '☀️' : '🌙';
        btn.title = theme === 'dark' ? 'Alternar para modo claro' : 'Alternar para modo escuro';
    }

    function initSimulator() {
        const simContainer = document.querySelector('[data-simulator]');
        if (!simContainer) return;

        const autoSelect = document.getElementById('automovelId');
        const inicioInput = document.getElementById('dataInicio');
        const fimInput = document.getElementById('dataFim');
        const seguroInput = document.getElementById('incluirSeguro');
        const creditoInput = document.getElementById('solicitarCredito');
        const parcelasGroup = document.getElementById('parcelasGroup');
        const parcelasInput = document.getElementById('parcelasDesejadas');

        const outDias = document.getElementById('simDias');
        const outDiarias = document.getElementById('simDiarias');
        const outSeguro = document.getElementById('simSeguro');
        const outTotal = document.getElementById('simTotal');
        const outParcela = document.getElementById('simParcela');

        function getDiaria() {
            if (autoSelect && autoSelect.tagName === 'SELECT') {
                const opt = autoSelect.options[autoSelect.selectedIndex];
                return parseFloat(opt?.getAttribute('data-diaria') || '0');
            }
            return parseFloat(simContainer.getAttribute('data-diaria') || '0');
        }

        function recalcular() {
            const diaria = getDiaria();
            const inicio = inicioInput?.value;
            const fim = fimInput?.value;
            const seguro = seguroInput ? seguroInput.checked : false;
            const credito = creditoInput ? creditoInput.checked : false;
            const parcelas = credito && parcelasInput ? Math.max(2, parseInt(parcelasInput.value || '2', 10)) : 1;

            if (parcelasGroup) {
                parcelasGroup.style.display = credito ? 'flex' : 'none';
            }

            let dias = 1;
            if (inicio && fim) {
                const d1 = new Date(inicio + 'T00:00:00');
                const d2 = new Date(fim + 'T00:00:00');
                const diff = Math.round((d2 - d1) / (1000 * 60 * 60 * 24));
                dias = Math.max(diff, 1);
            }

            const valorDiarias = diaria * dias;
            const valorSeguro = seguro ? 35.0 * dias : 0.0;
            const base = valorDiarias + valorSeguro;

            let total = base;
            let valorParcela = base;
            if (credito) {
                const i = 0.0199;
                const fator = Math.pow(1 + i, parcelas);
                valorParcela = base * (i * fator) / (fator - 1);
                total = valorParcela * parcelas;
            }

            const fmt = (v) => 'R$ ' + v.toLocaleString('pt-BR', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
            if (outDias) outDias.textContent = dias + (dias === 1 ? ' dia' : ' dias');
            if (outDiarias) outDiarias.textContent = fmt(valorDiarias);
            if (outSeguro) outSeguro.textContent = fmt(valorSeguro);
            if (outTotal) outTotal.textContent = fmt(total);
            if (outParcela) outParcela.textContent = credito
                ? `${parcelas}x de ${fmt(valorParcela)} (1,99% a.m.)`
                : `À vista (${fmt(total)})`;
        }

        [autoSelect, inicioInput, fimInput, seguroInput, creditoInput, parcelasInput].forEach(el => {
            if (el) {
                el.addEventListener('change', recalcular);
                el.addEventListener('input', recalcular);
            }
        });
        recalcular();
    }

    function initAuthTabs() {
        const tabs = document.querySelectorAll('[data-tab-target]');
        if (!tabs.length) return;
        tabs.forEach(btn => {
            btn.addEventListener('click', () => {
                const target = btn.getAttribute('data-tab-target');
                tabs.forEach(b => b.classList.remove('active'));
                btn.classList.add('active');
                document.querySelectorAll('[data-tab-panel]').forEach(p => {
                    p.style.display = p.getAttribute('data-tab-panel') === target ? 'block' : 'none';
                });
            });
        });
    }

    window.preencherDemo = function (email, senha) {
        const emailInput = document.getElementById('email');
        const senhaInput = document.getElementById('senha');
        if (emailInput && senhaInput) {
            emailInput.value = email;
            senhaInput.value = senha;
            document.getElementById('loginForm')?.submit();
        }
    };

    window.editarVeiculo = function (btn) {
        document.getElementById('autoId').value = btn.dataset.id || '';
        document.getElementById('autoMarca').value = btn.dataset.marca || '';
        document.getElementById('autoModelo').value = btn.dataset.modelo || '';
        document.getElementById('autoAno').value = btn.dataset.ano || 2025;
        document.getElementById('autoPlaca').value = btn.dataset.placa || '';
        document.getElementById('autoMatricula').value = btn.dataset.matricula || '';
        document.getElementById('autoCategoria').value = btn.dataset.categoria || 'SEDAN';
        document.getElementById('autoCor').value = btn.dataset.cor || '';
        document.getElementById('autoCambio').value = btn.dataset.cambio || '';
        document.getElementById('autoCombustivel').value = btn.dataset.combustivel || '';
        document.getElementById('autoDiaria').value = btn.dataset.diaria || '';
        document.getElementById('autoKm').value = btn.dataset.km || 0;
        document.getElementById('autoDescricao').value = btn.dataset.descricao || '';
        document.getElementById('formTituloFrota').textContent = 'Editar Veículo #' + btn.dataset.id;
        window.scrollTo({ top: 0, behavior: 'smooth' });
    };

    window.limparFormFrota = function () {
        document.getElementById('frotaForm')?.reset();
        document.getElementById('autoId').value = '';
        document.getElementById('formTituloFrota').textContent = 'Cadastrar Novo Veículo';
    };
})();
