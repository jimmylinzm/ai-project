<template>
  <div class="math-game">
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h2><i class="bi bi-calculator"></i> 数学益智游戏</h2>
      <div class="d-flex gap-3">
        <div class="card p-3 text-center">
          <h5 class="mb-0">目标数字</h5>
          <h3 class="mb-0 text-primary">{{ targetNumber }}</h3>
        </div>
        <div class="card p-3 text-center">
          <h5 class="mb-0">得分</h5>
          <h3 class="mb-0 text-success">{{ score }}</h3>
        </div>
        <div class="card p-3 text-center">
          <h5 class="mb-0">剩余时间</h5>
          <h3 class="mb-0" :class="timeLeft <= 10 ? 'text-danger' : 'text-warning'">{{ timeLeft }}秒</h3>
        </div>
      </div>
    </div>

    <!-- 游戏区域 -->
    <div id="game-area" class="game-area position-relative" :style="{ height: gameHeight + 'px' }">
      <!-- 下落的算式 -->
      <div v-for="(item, index) in fallingItems" :key="index"
           class="falling-item position-absolute"
           :style="{ left: item.x + 'px', top: item.y + 'px' }">
        <div class="bubble">
          <div class="expression">{{ item.expression }}</div>
        </div>
      </div>

    <!-- 语音状态提示 -->
    <div v-if="gameRunning" class="voice-status text-center mt-3">
      <div class="card p-3" :class="isListening ? 'border-primary' : 'border-secondary'">
        <i class="bi" :class="isListening ? 'bi-mic-fill text-primary' : 'bi-mic text-secondary'"></i>
        <span class="ms-2">{{ voiceStatus }}</span>
      </div>
      <p class="mt-2 text-muted">说"对"或"正确"选择等于目标数字的算式，说"错"或"错误"跳过</p>
    </div>
    </div>

    <!-- 开始按钮 -->
    <div v-if="!gameRunning && !gameOver" class="text-center mt-4">
      <button class="btn btn-lg btn-primary" @click="startGame">
        <i class="bi bi-play-circle"></i> 开始游戏
      </button>
      <p class="mt-3 text-muted">规则：系统会显示一个目标数字和一道算式，用语音回答"对/正确"或"错/错误"，答对加10分，答错扣5分</p>
    </div>

    <!-- 游戏结束 -->
    <div v-if="gameOver" class="text-center mt-4">
      <div class="card p-5">
        <h3>游戏结束！</h3>
        <h2 class="my-3">最终得分：{{ score }}</h2>
        <p v-if="score >= 100" class="text-success">太棒了！你是数学天才！🎉</p>
        <p v-else-if="score >= 50" class="text-warning">不错！继续加油！💪</p>
        <p v-else class="text-danger">还需要多加练习哦！📚</p>
        <button class="btn btn-lg btn-success" @click="startGame">
          <i class="bi bi-arrow-repeat"></i> 再玩一次
        </button>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'MathGame',
  data() {
    return {
      gameRunning: false,
      gameOver: false,
      score: 0,
      timeLeft: 60,
      targetNumber: 0,
      fallingItems: [],
      gameInterval: null,
      gameHeight: 500,
      gameWidth: 0,
      isListening: false,
      voiceStatus: '语音识别未启动',
      recognition: null,
      waitingForAnswer: false
    }
  },
  mounted() {
    this.updateGameWidth()
    window.addEventListener('resize', this.updateGameWidth)
    this.initSpeechRecognition()
  },
  beforeUnmount() {
    window.removeEventListener('resize', this.updateGameWidth)
    this.stopGame()
    this.stopSpeechRecognition()
  },
  methods: {
    updateGameWidth() {
      const gameArea = document.getElementById('game-area')
      if (gameArea) {
        this.gameWidth = gameArea.offsetWidth
      }
    },
    initSpeechRecognition() {
      if ('webkitSpeechRecognition' in window || 'SpeechRecognition' in window) {
        const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition
        this.recognition = new SpeechRecognition()
        this.recognition.lang = 'zh-CN'
        this.recognition.continuous = true
        this.recognition.interimResults = false

        this.recognition.onstart = () => {
          this.isListening = true
          this.voiceStatus = '正在聆听...'
        }

        this.recognition.onresult = (event) => {
          const last = event.results.length - 1
          const command = event.results[last][0].transcript.trim().toLowerCase()
          console.log('语音命令:', command)
          this.processVoiceCommand(command)
        }

        this.recognition.onerror = (event) => {
          console.error('语音识别错误:', event.error)
          this.voiceStatus = '语音识别错误: ' + event.error
          this.isListening = false
        }

        this.recognition.onend = () => {
          if (this.gameRunning && this.isListening) {
            // 如果游戏还在运行且之前在监听，重新启动
            try {
              this.recognition.start()
            } catch (e) {
              console.log('语音识别重启失败')
            }
          } else {
            this.isListening = false
            this.voiceStatus = '语音识别已停止'
          }
        }
      } else {
        this.voiceStatus = '您的浏览器不支持语音识别'
      }
    },
    startSpeechRecognition() {
      if (this.recognition) {
        try {
          this.recognition.start()
          this.voiceStatus = '正在启动语音识别...'
        } catch (e) {
          console.error('启动语音识别失败:', e)
        }
      }
    },
    stopSpeechRecognition() {
      if (this.recognition) {
        try {
          this.recognition.stop()
        } catch (e) {
          console.error('停止语音识别失败:', e)
        }
      }
      this.isListening = false
      this.voiceStatus = '语音识别已停止'
    },
    processVoiceCommand(command) {
      if (!this.gameRunning || this.fallingItems.length === 0 || !this.waitingForAnswer) return

      const isCorrect = command.includes('对') || command.includes('正确') || command.includes('是')
      const isWrong = command.includes('错') || command.includes('错误') || command.includes('不是')

      if (isCorrect || isWrong) {
        const item = this.fallingItems[0] // 只有一道题

        if (isCorrect) {
          // 用户说"对"，检查是否真的等于目标数字
          if (item.result === this.targetNumber) {
            this.score += 10
            this.playSound('correct')
            this.voiceStatus = '回答正确！+10分'
          } else {
            this.score = Math.max(0, this.score - 5)
            this.playSound('wrong')
            this.voiceStatus = '回答错误！-5分'
          }
        } else if (isWrong) {
          // 用户说"错"，检查是否真的不等于目标数字
          if (item.result !== this.targetNumber) {
            this.score += 10
            this.playSound('correct')
            this.voiceStatus = '判断正确！+10分'
          } else {
            this.score = Math.max(0, this.score - 5)
            this.playSound('wrong')
            this.voiceStatus = '判断错误！-5分'
          }
        }

        // 移除当前题目
        this.fallingItems = []
        this.waitingForAnswer = false

        // 延迟一下再出下一道题
        setTimeout(() => {
          if (this.gameRunning) {
            this.spawnItem()
          }
        }, 1000)
      }
    },
    startGame() {
      this.gameRunning = true
      this.gameOver = false
      this.score = 0
      this.timeLeft = 60
      this.fallingItems = []
      this.generateTargetNumber()

      // 启动语音识别
      this.startSpeechRecognition()

      // 倒计时
      this.gameInterval = setInterval(() => {
        this.timeLeft--
        if (this.timeLeft <= 0) {
          this.endGame()
        }
      }, 1000)

      // 出第一道题
      this.spawnItem()
    },
    stopGame() {
      this.gameRunning = false
      this.stopSpeechRecognition()
      if (this.gameInterval) {
        clearInterval(this.gameInterval)
        this.gameInterval = null
      }
    },
    endGame() {
      this.stopGame()
      this.gameOver = true
    },
    generateTargetNumber() {
      this.targetNumber = Math.floor(Math.random() * 10) + 1
    },
    spawnItem() {
      if (this.waitingForAnswer || !this.gameRunning) return

      // 50%概率生成等于目标数字的算式，50%概率生成不等于的
      const shouldMatch = Math.random() > 0.5
      let expression, result

      if (shouldMatch) {
        // 生成等于目标数字的算式
        const isAddition = Math.random() > 0.5
        if (isAddition) {
          const num1 = Math.floor(Math.random() * (this.targetNumber + 1))
          const num2 = this.targetNumber - num1
          expression = `${num1} + ${num2}`
          result = this.targetNumber
        } else {
          const num1 = this.targetNumber + Math.floor(Math.random() * 10)
          const num2 = num1 - this.targetNumber
          expression = `${num1} - ${num2}`
          result = this.targetNumber
        }
      } else {
        // 生成不等于目标数字的算式
        const num1 = Math.floor(Math.random() * 10)
        const num2 = Math.floor(Math.random() * 10)
        const isAddition = Math.random() > 0.5

        if (isAddition) {
          expression = `${num1} + ${num2}`
          result = num1 + num2
        } else {
          expression = `${Math.max(num1, num2)} - ${Math.min(num1, num2)}`
          result = Math.max(num1, num2) - Math.min(num1, num2)
        }

        // 确保不等于目标数字
        if (result === this.targetNumber) {
          result = (result + 1) % 20
          if (result === this.targetNumber) {
            result = (result + 1) % 20
          }
        }
      }

      const item = {
        expression: expression,
        result: result,
        x: (this.gameWidth - 120) / 2, // 居中显示
        y: 100, // 固定位置
        speed: 0 // 不下落
      }

      this.fallingItems.push(item)
      this.waitingForAnswer = true
      this.voiceStatus = '请回答：这个算式等于目标数字吗？'
    },
    checkAnswer(item) {
      // 这个方法已弃用，现在使用语音识别
    },
    removeItem(item) {
      const index = this.fallingItems.indexOf(item)
      if (index > -1) {
        this.fallingItems.splice(index, 1)
      }
    },
    playSound(type) {
      // 创建简单的音效
      const audioContext = new (window.AudioContext || window.webkitAudioContext)()
      const oscillator = audioContext.createOscillator()
      const gainNode = audioContext.createGain()

      oscillator.connect(gainNode)
      gainNode.connect(audioContext.destination)

      if (type === 'correct') {
        oscillator.frequency.setValueAtTime(523.25, audioContext.currentTime) // C5
        oscillator.frequency.setValueAtTime(659.25, audioContext.currentTime + 0.1) // E5
        oscillator.frequency.setValueAtTime(783.99, audioContext.currentTime + 0.2) // G5
      } else {
        oscillator.frequency.setValueAtTime(200, audioContext.currentTime)
        oscillator.frequency.setValueAtTime(150, audioContext.currentTime + 0.1)
      }

      gainNode.gain.setValueAtTime(0.3, audioContext.currentTime)
      gainNode.gain.exponentialRampToValueAtTime(0.01, audioContext.currentTime + 0.3)

      oscillator.start(audioContext.currentTime)
      oscillator.stop(audioContext.currentTime + 0.3)
    }
  },
  watch: {
    fallingItems: {
      handler() {
        // 不需要下落逻辑，题目固定显示
      },
      deep: true
    }
  }
}
</script>

<style scoped>
.game-area {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 10px;
  overflow: hidden;
  border: 3px solid #4a3f8c;
}

.falling-item {
  cursor: pointer;
  transition: transform 0.1s;
}

.falling-item:hover {
  transform: scale(1.1);
}

.bubble {
  width: 120px;
  height: 60px;
  border-radius: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.5rem;
  font-weight: bold;
  color: white;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: 3px solid #4a3f8c;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.3);
  animation: float 2s ease-in-out infinite;
}

.expression {
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.3);
}

@keyframes float {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-10px);
  }
}

.card {
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}
</style>