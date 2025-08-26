document.addEventListener('DOMContentLoaded', function() {
    // 单词卡片点击效果
    const wordCards = document.querySelectorAll('.word-card');
    wordCards.forEach(card => {
        card.addEventListener('click', function(e) {
            if (e.target.tagName !== 'INPUT') {
                const checkbox = this.querySelector('input[type="checkbox"]');
                checkbox.checked = !checkbox.checked;
                checkbox.dispatchEvent(new Event('change'));
            }
        });
    });

    // 结果页面图表
    const resultPage = document.getElementById('vocabComparisonChart');
    if (resultPage) {
        const ctx = document.getElementById('vocabComparisonChart').getContext('2d');
        const vocab = parseInt(document.querySelector('.vocab-result .display-1').textContent);

        const levels = [
            {label: '日常交流', value: 3000},
            {label: '大学四级', value: 4500},
            {label: '大学六级', value: 6000},
            {label: '专业八级', value: 13000},
            {label: '母语水平', value: 20000}
        ];

        const labels = levels.map(l => l.label);
        const values = levels.map(l => l.value);

        new Chart(ctx, {
            type: 'bar',
            data: {
                labels: labels,
                datasets: [{
                    label: '参考词汇量',
                    data: values,
                    backgroundColor: 'rgba(54, 162, 235, 0.5)',
                    borderColor: 'rgba(54, 162, 235, 1)',
                    borderWidth: 1
                }, {
                    label: '您的词汇量',
                    data: [vocab, vocab, vocab, vocab, vocab],
                    type: 'line',
                    borderColor: 'rgba(255, 99, 132, 1)',
                    borderWidth: 2,
                    fill: false
                }]
            },
            options: {
                scales: {
                    y: {
                        beginAtZero: true,
                        title: {
                            display: true,
                            text: '词汇量'
                        }
                    }
                }
            }
        });
    }

    // 验证页面图表
    const validationPage = document.getElementById('comparisonChart');
    if (validationPage) {
        const comparisons = JSON.parse(document.getElementById('comparisonData').textContent);
        const ourEstimates = comparisons.map(c => c.ourEstimate);
        const externalEstimates = comparisons.map(c => c.externalEstimate);
        const labels = comparisons.map((c, i) => `测试 ${i+1}`);

        const ctx = document.getElementById('comparisonChart').getContext('2d');
        new Chart(ctx, {
            type: 'line',
            data: {
                labels: labels,
                datasets: [
                    {
                        label: '本系统估算',
                        data: ourEstimates,
                        borderColor: 'rgb(75, 192, 192)',
                        backgroundColor: 'rgba(75, 192, 192, 0.5)',
                        tension: 0.1
                    },
                    {
                        label: 'testyourvocab.com',
                        data: externalEstimates,
                        borderColor: 'rgb(255, 99, 132)',
                        backgroundColor: 'rgba(255, 99, 132, 0.5)',
                        tension: 0.1
                    }
                ]
            },
            options: {
                scales: {
                    y: {
                        beginAtZero: false,
                        title: {
                            display: true,
                            text: '词汇量估算'
                        }
                    }
                }
            }
        });
    }
});