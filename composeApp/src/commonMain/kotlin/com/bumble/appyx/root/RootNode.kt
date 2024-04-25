package com.bumble.appyx.root

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.bumble.appyx.components.backstack.BackStack
import com.bumble.appyx.components.backstack.BackStackModel
import com.bumble.appyx.components.backstack.activeElement
import com.bumble.appyx.components.backstack.operation.pop
import com.bumble.appyx.components.backstack.operation.push
import com.bumble.appyx.components.backstack.ui.parallax.BackStackParallax
import com.bumble.appyx.navigation.node.Node
import com.bumble.appyx.child.ChildNode1
import com.bumble.appyx.child.ChildNode2
import com.bumble.appyx.navigation.composable.AppyxNavigationContainer
import com.bumble.appyx.navigation.modality.NodeContext
import com.bumble.appyx.root.RootNode.NavTarget
import com.bumble.appyx.root.RootNode.NavTarget.Child1
import com.bumble.appyx.root.RootNode.NavTarget.Child2
import com.bumble.appyx.utils.multiplatform.Parcelable
import com.bumble.appyx.utils.multiplatform.Parcelize
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class RootNode(
    nodeContext: NodeContext,
    private val backStack: BackStack<NavTarget> = BackStack(
        model = BackStackModel(
            initialTargets = listOf(Child1),
            savedStateMap = nodeContext.savedStateMap
        ),
        visualisation = { BackStackParallax(it) }
    )
) : Node<NavTarget>(
    nodeContext = nodeContext,
    appyxComponent = backStack
) {

    sealed class NavTarget : Parcelable {
        @Parcelize
        data object Child1 : NavTarget()

        @Parcelize
        data object Child2 : NavTarget()
    }

    override fun buildChildNode(navTarget: NavTarget, nodeContext: NodeContext): Node<*> =
        when (navTarget) {
            is Child1 -> ChildNode1(nodeContext)
            is Child2 -> ChildNode2(nodeContext, ::swapChildren)
        }

    init {
        initAnimation()
    }

    private fun initAnimation() {
        lifecycle.coroutineScope.launch {
            while (true) {
                delay(2000)
                swapChildren()
            }
        }
    }

    private fun swapChildren() {
        if (backStack.model.activeElement.interactionTarget == Child1) {
            backStack.push(Child2)
        } else {
            backStack.pop()
        }
    }

    @Composable
    override fun Content(modifier: Modifier) {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = modifier.fillMaxSize()
        ) {
            AppyxNavigationContainer(
                appyxComponent = backStack,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
