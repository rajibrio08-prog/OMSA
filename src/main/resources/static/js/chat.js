document.addEventListener("DOMContentLoaded", function () {

    const username = document.getElementById("loggedUser")?.value;

    const socket = new SockJS('/ws');
    const stompClient = Stomp.over(socket);
    stompClient.debug = null;

    const messageBox = document.getElementById("chatMessages");
    const input = document.getElementById("chatInput");
    const sendBtn = document.getElementById("sendBtn");

    function subscribePersonal() {
        stompClient.subscribe('/topic/user.' + username, function (msg) {
            const body = JSON.parse(msg.body);
            appendMessage(
                (body.sender ? body.sender + ": " : "") + body.content,
                body.sender === username
            );
        });
    }

    stompClient.connect({}, function () {

        console.log("Connected");

        subscribePersonal();

        stompClient.subscribe('/topic/onlineUsers', function (msg) {
            const list = JSON.parse(msg.body);
            updateOnlineUserList(list);
        });

    }, function (err) {
        console.error("STOMP error", err);
    });

    function appendMessage(text, isOwn = false) {
        if (!messageBox) return;
        const div = document.createElement("div");
        div.className =
            "p-2 rounded-lg mb-2 " +
            (isOwn ? "bg-indigo-200 text-right" : "bg-gray-200");
        div.innerText = text;
        messageBox.appendChild(div);
        messageBox.scrollTop = messageBox.scrollHeight;
    }


    function loadOnlineUsers() {
        fetch("/online-users")
            .then(res => res.json())
            .then(list => updateOnlineUserList(list))
            .catch(err => console.warn("loadOnlineUsers failed", err));
    }

    // ---------------------------------------------------------
    // 🔥🔥 YOUR REQUESTED TEMPLATE PLACED CORRECTLY HERE 🔥🔥
    // ---------------------------------------------------------
    function updateOnlineUserList(users) {
        const box = document.getElementById("onlineUsers");
        if (!box) return;

        let html = "";

        users.forEach(user => {

            html += `
              <div class="flex items-center justify-between gap-2 p-2 border-b cursor-pointer">
                  <div class="flex items-center gap-2">
                      <span class="w-3 h-3 rounded-full bg-green-500"></span>
                      <span>${user}</span>
                  </div>
                  <button 
                    onclick="openChatWindow('${user}')"
                    class="text-sm px-2 py-1 bg-indigo-600 text-white rounded">
                    Chat
                  </button>
              </div>
            `;
        });

        box.innerHTML = html;
    }
    // ---------------------------------------------------------


    // 🔥 openChatWindow receives user correctly now
    window.openChatWindow = function (receiver) {

        console.log("Chat start with:", receiver);

        const box = document.getElementById("chatBox");
        const floatBtn = document.getElementById("chatToggleButton");

        document.getElementById("chatReceiver").value = receiver;

        if (!box) return;

        box.classList.remove("hidden");

        if (floatBtn) floatBtn.style.display = "none";

        try { loadOnlineUsers(); } catch (_) {}
    };


    window.toggleChat = function () {
        const box = document.getElementById("chatBox");
        const floatBtn = document.getElementById("chatToggleButton");

        if (!box) return;

        box.classList.toggle("hidden");

        if (!box.classList.contains("hidden")) {
            try { loadOnlineUsers(); } catch (e) { console.warn(e); }
        }

        if (floatBtn) {
            floatBtn.style.display =
                box.classList.contains("hidden") ? "block" : "none";
        }
    };


    if (sendBtn) {
        sendBtn.addEventListener("click", function () {
            const content = input.value.trim();
            if (!content) return;

            const receiver = document.getElementById("chatReceiver")?.value;

            stompClient.send(
                "/app/chat.send",
                {},
                JSON.stringify({
                    sender: username,
                    receiver: receiver,
                    content: content
                })
            );

            appendMessage("Me: " + content, true);
            input.value = "";
        });
    }

}); // END DOMContentLoaded
